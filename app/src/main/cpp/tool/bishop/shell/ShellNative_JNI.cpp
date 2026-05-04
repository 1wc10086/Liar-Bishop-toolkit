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

#include <jni.h>
#include <cstdio>
#include <chrono>
#include "tool/bishop/shell/ShellProcessor.hpp"
#include "tool/bishop/shell/IFunctionPlugin.hpp"
#include "common/jni_helper.hpp"
#include "common/file_utils.hpp"

static constexpr int kSuccess         = 0;
static constexpr int kErrFileNotExist = 1;
static constexpr int kErrFuncNotFound = 2;
static constexpr int kErrExecFailed   = 3;

static std::string makeResult(int code, double t = 0.0, const std::string& out = "") {
    char buf[64];
    snprintf(buf, sizeof(buf), "%d:%.4f", code, t);
    return out.empty() ? std::string(buf) : std::string(buf) + ":" + out;
}

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_loadConfig(
    JNIEnv* env, jclass, jobject assetManager) {
    return ShellProcessor::loadConfig(env, assetManager) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jobjectArray JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_matchFunctions(
    JNIEnv* env, jclass, jstring jPath) {

    auto path = JniHelper::jstringToString(env, jPath);
    if (!FileUtils::fileExists(path)) {
        JniHelper::throwRuntimeException(env, std::to_string(kErrFileNotExist));
        return nullptr;
    }

    bool isDir   = FileUtils::isDirectory(path);
    auto matches = ShellProcessor::matchFunctions(path, isDir);

    auto resultCls = env->FindClass("com/liar/byzymz/bishop/tookit/ui/screen/create/shell/model/FunctionMatch");
    if (!resultCls) return nullptr;
    auto resultCtor = env->GetMethodID(resultCls, "<init>",
        "(Ljava/lang/String;Ljava/lang/String;[Lcom/liar/byzymz/bishop/tookit/ui/screen/create/shell/model/ParamInfo;)V");

    auto paramCls  = env->FindClass("com/liar/byzymz/bishop/tookit/ui/screen/create/shell/model/ParamInfo");
    auto paramCtor = env->GetMethodID(paramCls, "<init>",
        "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V");

    auto arr = env->NewObjectArray((jsize)matches.size(), resultCls, nullptr);

    for (size_t i = 0; i < matches.size(); ++i) {
        auto& cfg = matches[i];
        auto jName    = JniHelper::stringToJstring(env, cfg.getFuncName());
        auto jOutPath = JniHelper::stringToJstring(env, cfg.generateOutputPath(path));

        auto pArr = env->NewObjectArray((jsize)cfg.params.size(), paramCls, nullptr);
        for (size_t j = 0; j < cfg.params.size(); ++j) {
            auto& param = cfg.params[j];
            auto jPName = JniHelper::stringToJstring(env, param.name);
            auto jPType = JniHelper::stringToJstring(env, param.type);
            auto jPDef  = JniHelper::stringToJstring(env, param.defaultValue);
            auto pObj   = env->NewObject(paramCls, paramCtor, jPName, jPType, jPDef);
            env->SetObjectArrayElement(pArr, j, pObj);
            env->DeleteLocalRef(jPName); env->DeleteLocalRef(jPType);
            env->DeleteLocalRef(jPDef);  env->DeleteLocalRef(pObj);
        }
        auto matchObj = env->NewObject(resultCls, resultCtor, jName, jOutPath, pArr);
        env->SetObjectArrayElement(arr, i, matchObj);
        env->DeleteLocalRef(jName); env->DeleteLocalRef(jOutPath);
        env->DeleteLocalRef(pArr);  env->DeleteLocalRef(matchObj);
    }
    env->DeleteLocalRef(resultCls); env->DeleteLocalRef(paramCls);
    return arr;
}

JNIEXPORT jstring JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_executeFunction(
    JNIEnv* env, jclass, jstring jFuncName, jobjectArray jParams) {

    auto funcName = JniHelper::jstringToString(env, jFuncName);
    const FunctionConfig* cfg = nullptr;
    for (auto& c : ShellProcessor::getConfigs())
        if (c.getFuncName() == funcName) { cfg = &c; break; }

    if (!cfg) return JniHelper::stringToJstring(env, makeResult(kErrFuncNotFound));

    std::map<std::string, std::string> params;
    jsize n = env->GetArrayLength(jParams);
    for (jsize i = 0; i < n; ++i) {
        auto js = (jstring)env->GetObjectArrayElement(jParams, i);
        auto s  = JniHelper::jstringToString(env, js);
        env->DeleteLocalRef(js);
        auto pos = s.find(':');
        if (pos != std::string::npos)
            params[s.substr(0, pos)] = s.substr(pos + 1);
    }

    double elapsed = 0.0;
    bool ok = ShellProcessor::executeFunction(*cfg, params, elapsed);
    return JniHelper::stringToJstring(env, makeResult(ok ? kSuccess : kErrExecFailed, elapsed));
}

// —— 新增直接基于 C++ Kernel 遍历的高速批量执行通道 ——
JNIEXPORT jstring JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_executeBatchFunction(
    JNIEnv* env, jclass, jstring jFuncName, jstring jInputFolder, jstring jOutputFolder, jobjectArray jExtraParams) {

    auto funcName = JniHelper::jstringToString(env, jFuncName);
    const FunctionConfig* cfg = nullptr;
    for (auto& c : ShellProcessor::getConfigs())
        if (c.getFuncName() == funcName) { cfg = &c; break; }

    if (!cfg) return JniHelper::stringToJstring(env, makeResult(kErrFuncNotFound));

    std::string inFolder = JniHelper::jstringToString(env, jInputFolder);
    std::string outFolder = JniHelper::jstringToString(env, jOutputFolder);

    std::map<std::string, std::string> params;
    jsize n = env->GetArrayLength(jExtraParams);
    for (jsize i = 0; i < n; ++i) {
        auto js = (jstring)env->GetObjectArrayElement(jExtraParams, i);
        auto s  = JniHelper::jstringToString(env, js);
        env->DeleteLocalRef(js);
        auto pos = s.find(':');
        if (pos != std::string::npos)
            params[s.substr(0, pos)] = s.substr(pos + 1);
    }

    auto res = ShellProcessor::executeBatch(*cfg, inFolder, outFolder, params);
    
    char buf[128];
    // Format: "ErrorCode:ElapsedTime:SuccessCount:FailedCount"
    snprintf(buf, sizeof(buf), "%d:%.4f:%d:%d", kSuccess, res.elapsed, res.successCount, res.failCount);
    return JniHelper::stringToJstring(env, buf);
}

JNIEXPORT jobjectArray JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_getRegisteredPlugins(
    JNIEnv* env, jclass) {
    return JniHelper::vectorToJstringArray(env, PluginFactory::get().ids());
}

JNIEXPORT jobjectArray JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_getAllFunctions(
    JNIEnv* env, jclass) {

    auto& cfgs = ShellProcessor::getConfigs();
    auto resultCls = env->FindClass("com/liar/byzymz/bishop/tookit/ui/screen/create/shell/model/FunctionMatch");
    auto resultCtor = env->GetMethodID(resultCls, "<init>",
        "(Ljava/lang/String;Ljava/lang/String;[Lcom/liar/byzymz/bishop/tookit/ui/screen/create/shell/model/ParamInfo;)V");
    auto paramCls  = env->FindClass("com/liar/byzymz/bishop/tookit/ui/screen/create/shell/model/ParamInfo");
    auto paramCtor = env->GetMethodID(paramCls, "<init>",
        "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V");

    auto arr = env->NewObjectArray((jsize)cfgs.size(), resultCls, nullptr);
    for (size_t i = 0; i < cfgs.size(); ++i) {
        auto& c = cfgs[i];
        auto jName    = JniHelper::stringToJstring(env, c.getFuncName());
        auto jEmpty   = JniHelper::stringToJstring(env, "");
        auto pArr     = env->NewObjectArray((jsize)c.params.size(), paramCls, nullptr);
        for (size_t j = 0; j < c.params.size(); ++j) {
            auto& pm   = c.params[j];
            auto jPN   = JniHelper::stringToJstring(env, pm.name);
            auto jPT   = JniHelper::stringToJstring(env, pm.type);
            auto jPD   = JniHelper::stringToJstring(env, pm.defaultValue);
            auto pObj  = env->NewObject(paramCls, paramCtor, jPN, jPT, jPD);
            env->SetObjectArrayElement(pArr, j, pObj);
            env->DeleteLocalRef(jPN); env->DeleteLocalRef(jPT);
            env->DeleteLocalRef(jPD); env->DeleteLocalRef(pObj);
        }
        auto mObj = env->NewObject(resultCls, resultCtor, jName, jEmpty, pArr);
        env->SetObjectArrayElement(arr, i, mObj);
        env->DeleteLocalRef(jName); env->DeleteLocalRef(jEmpty);
        env->DeleteLocalRef(pArr);  env->DeleteLocalRef(mObj);
    }
    env->DeleteLocalRef(resultCls); env->DeleteLocalRef(paramCls);
    return arr;
}

JNIEXPORT jstring JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_getInputExtension(
    JNIEnv* env, jclass, jstring jFuncName) {
    return JniHelper::stringToJstring(env,
        ShellProcessor::getInputExtension(JniHelper::jstringToString(env, jFuncName)));
}

JNIEXPORT jstring JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_getOutputExtension(
    JNIEnv* env, jclass, jstring jFuncName) {
    return JniHelper::stringToJstring(env,
        ShellProcessor::getOutputExtension(JniHelper::jstringToString(env, jFuncName)));
}

JNIEXPORT jstring JNICALL
Java_com_liar_byzymz_bishop_tookit_util_native_ShellNative_generateOutputFileName(
    JNIEnv* env, jclass, jstring jFuncName, jstring jInputFile) {
    return JniHelper::stringToJstring(env,
        ShellProcessor::generateOutputFileName(
            JniHelper::jstringToString(env, jFuncName),
            JniHelper::jstringToString(env, jInputFile)));
}

}