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

#include "IFunctionPlugin.hpp"

#include "plugins/BS_Plugins.hpp"

namespace {
    /**
     * 插件初始化函数
     * 所有插件通过 REGISTER_PLUGIN 宏自动注册到 PluginFactory
     * 这个函数在静态初始化时被调用
     */
    void initializePlugins() {
        // 插件会通过静态初始化自动注册
        // 这里不需要手动注册，只需要包含插件文件即可
    }
    
    /**
     * 静态初始化器
     * 在程序启动时自动执行插件注册
     */
    struct PluginInitializer {
        PluginInitializer() {
            initializePlugins();
        }
    };
    
    // 创建静态实例，触发初始化
    static PluginInitializer g_pluginInitializer;
}
