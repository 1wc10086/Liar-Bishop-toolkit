/*
 * Liar-Bishop-toolkit - Android toolkit for Bishop file formats
 * Copyright (c) 2026 BYZYMZ
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

#pragma once
#include <vector>
#include <queue>
#include <thread>
#include <mutex>
#include <condition_variable>
#include <functional>
#include <atomic>
#include <future>
#include <unordered_set>
#include <string>
#include <string_view>
#include <filesystem>

class ThreadPool {
public:
    explicit ThreadPool(size_t n) {
        workers_.reserve(n);
        for (size_t i = 0; i < n; ++i)
            workers_.emplace_back([this] {
                for (;;) {
                    std::function<void()> task;
                    {
                        std::unique_lock<std::mutex> lk(mu_);
                        cv_.wait(lk, [this] { return stop_ || !q_.empty(); });
                        if (stop_ && q_.empty()) return;
                        task = std::move(q_.front());
                        q_.pop();
                    }
                    task();
                }
            });
    }

    ~ThreadPool() {
        { std::lock_guard<std::mutex> lk(mu_); stop_ = true; }
        cv_.notify_all();
        for (auto& w : workers_) w.join();
    }

    template<typename F, typename... Args>
    auto submit(F&& f, Args&&... args)
        -> std::future<std::invoke_result_t<F, Args...>>
    {
        using R = std::invoke_result_t<F, Args...>;
        auto task = std::make_shared<std::packaged_task<R()>>(
            [f = std::forward<F>(f),
             ...args = std::forward<Args>(args)]() mutable { return f(args...); }
        );
        std::future<R> fut = task->get_future();
        {
            std::lock_guard<std::mutex> lk(mu_);
            q_.push([task] { (*task)(); });
        }
        cv_.notify_one();
        return fut;
    }

    void submitVoid(std::function<void()> f) {
        { std::lock_guard<std::mutex> lk(mu_); q_.push(std::move(f)); }
        cv_.notify_one();
    }

    size_t threadCount() const noexcept { return workers_.size(); }
    size_t size()        const noexcept { return workers_.size(); } // 兼容旧接口

    ThreadPool(const ThreadPool&)            = delete;
    ThreadPool& operator=(const ThreadPool&) = delete;

private:
    std::vector<std::thread>           workers_;
    std::queue<std::function<void()>>  q_;
    std::mutex                         mu_;
    std::condition_variable            cv_;
    bool                               stop_ = false;
};

class Latch {
public:
    explicit Latch(int n) : cnt_(n) {}

    void countDown() {
        if (cnt_.fetch_sub(1, std::memory_order_acq_rel) == 1) {
            std::lock_guard<std::mutex> lk(mu_);
            cv_.notify_all();
        }
    }

    void wait() {
        std::unique_lock<std::mutex> lk(mu_);
        cv_.wait(lk, [this] { return cnt_.load(std::memory_order_acquire) <= 0; });
    }

private:
    std::atomic<int>        cnt_;
    std::mutex              mu_;
    std::condition_variable cv_;
};

class DirectoryCache {
public:
    void ensure(std::string_view dirPath) {
        std::string dp(dirPath);
        std::lock_guard<std::mutex> lk(mu_);
        if (!known_.insert(dp).second) return;
        std::error_code ec;
        std::filesystem::create_directories(dp, ec);
    }
    void clear() {
        std::lock_guard<std::mutex> lk(mu_);
        known_.clear();
    }
private:
    std::unordered_set<std::string> known_;
    std::mutex                      mu_;
};


inline ThreadPool& getGlobalPool() {
    static ThreadPool pool(
        std::min<size_t>(16,
        std::max<size_t>(4,
            static_cast<size_t>(std::thread::hardware_concurrency()) * 2)));
    return pool;
}

inline DirectoryCache& getGlobalDirCache() {
    static DirectoryCache cache;
    return cache;
}

inline void parallelFor(size_t count, const std::function<void(size_t)>& fn,
                        ThreadPool& pool = getGlobalPool()) {
    if (count == 0) return;
    if (count == 1) { fn(0); return; }

    Latch latch(static_cast<int>(count));
    for (size_t i = 0; i < count; ++i) {
        pool.submitVoid([i, &fn, &latch] {
            fn(i);
            latch.countDown();
        });
    }
    latch.wait();
}

inline void parallelForBatched(size_t count, size_t batchSize,
                               const std::function<void(size_t)>& fn,
                               ThreadPool& pool = getGlobalPool()) {
    if (count == 0) return;
    if (batchSize < 1) batchSize = 1;

    size_t numBatches = (count + batchSize - 1) / batchSize;
    Latch latch(static_cast<int>(numBatches));

    for (size_t b = 0; b < numBatches; ++b) {
        size_t begin = b * batchSize;
        size_t end   = std::min(begin + batchSize, count);
        pool.submitVoid([begin, end, &fn, &latch] {
            for (size_t i = begin; i < end; ++i) fn(i);
            latch.countDown();
        });
    }
    latch.wait();
}

namespace Rsb {
    using ThreadPool     = ::ThreadPool;
    using DirectoryCache = ::DirectoryCache;
    using Latch          = ::Latch;
}
