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
#include <string>
#include <map>
#include <vector>
#include <memory>

// ── 插件执行结果 ───────────────────────────────────────────────────────────────
struct PluginResult {
    bool        success = false;
    std::string output;   
    std::string error;

    static PluginResult ok(std::string out = "") {
        return { true, std::move(out), {} };
    }
    static PluginResult fail(std::string err = "") {
        return { false, {}, std::move(err) };
    }
};

// ── 插件接口 ──────────────────────────────────────────────────────────────────
class IFunctionPlugin {
public:
    virtual ~IFunctionPlugin() = default;
    virtual PluginResult execute(const std::map<std::string, std::string>& params) = 0;
};

// ── 工厂（单例） ───────────────────────────────────────────────────────────────
class PluginFactory {
public:
    using Creator = std::shared_ptr<IFunctionPlugin>(*)();

    static PluginFactory& get() {
        static PluginFactory inst;
        return inst;
    }

    void reg(const std::string& id, Creator c) { creators_[id] = c; }

    std::shared_ptr<IFunctionPlugin> create(const std::string& id) const {
        auto it = creators_.find(id);
        return it != creators_.end() ? it->second() : nullptr;
    }

    std::vector<std::string> ids() const {
        std::vector<std::string> v;
        v.reserve(creators_.size());
        for (auto& [k, _] : creators_) v.push_back(k);
        return v;
    }

private:
    PluginFactory() = default;
    std::map<std::string, Creator> creators_;
};

// ── 自动注册宏 ─────────────────────────────────────────────────────────────────
#define REGISTER_PLUGIN(Cls, Id)                                              \
    namespace {                                                               \
        ::std::shared_ptr<IFunctionPlugin> _create_##Cls() {                  \
            return ::std::make_shared<Cls>();                                 \
        }                                                                     \
        struct _Reg_##Cls {                                                   \
            _Reg_##Cls() { PluginFactory::get().reg((Id), _create_##Cls); }   \
        };                                                                    \
        static _Reg_##Cls _reg_inst_##Cls;                                    \
    }