/*
 Navicat Premium Dump SQL

 Source Server         : MySQL
 Source Server Type    : MySQL
 Source Server Version : 80045 (8.0.45)
 Source Host           : localhost:3306
 Source Schema         : process_eval_agent

 Target Server Type    : MySQL
 Target Server Version : 80045 (8.0.45)
 File Encoding         : 65001

 Date: 06/05/2026 15:14:11
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for behavior_event
-- ----------------------------
DROP TABLE IF EXISTS `behavior_event`;
CREATE TABLE `behavior_event`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `event_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `event_data` json NULL,
  `timestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_timestamp`(`session_id` ASC, `timestamp` ASC) USING BTREE,
  CONSTRAINT `behavior_event_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `coding_session` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of behavior_event
-- ----------------------------

-- ----------------------------
-- Table structure for class_info
-- ----------------------------
DROP TABLE IF EXISTS `class_info`;
CREATE TABLE `class_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `class_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `teacher_id` bigint NULL DEFAULT NULL,
  `semester` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of class_info
-- ----------------------------
INSERT INTO `class_info` VALUES (1, '计算机科学1班', NULL, '2026年春季', '2026-05-06 14:27:11');

-- ----------------------------
-- Table structure for code_snapshot
-- ----------------------------
DROP TABLE IF EXISTS `code_snapshot`;
CREATE TABLE `code_snapshot`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `content_hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `cursor_line` int NULL DEFAULT NULL,
  `cursor_column` int NULL DEFAULT NULL,
  `timestamp` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_timestamp`(`session_id` ASC, `timestamp` ASC) USING BTREE,
  CONSTRAINT `code_snapshot_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `coding_session` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of code_snapshot
-- ----------------------------
INSERT INTO `code_snapshot` VALUES (1, 2, 'solution.js', '// 起始代码\nfunction todoList() {\n    // TODO: 实现一个待办事项列表\n    \n    // 需要实现的功能：\n    // 1. 添加任务\n    // 2. 删除任务\n    // 3. 标记完成\n    // 4. 显示所有任务\n1111\n    \n}\n\n// 测试代码\nconst list = todoList();\nconsole.log(list);\n', 'e501a89aa64b0987e899c662ba3d226ec27de2eb27f2326e3942ce6a1bbf9fba', 10, 5, '2026-05-06 06:41:50');
INSERT INTO `code_snapshot` VALUES (2, 2, 'solution.js', 'function todoList() {\n    /**\n     * 待办事项列表应用\n     * 功能：\n     * 1. 添加任务（标题不能为空，不能重复）\n     * 2. 删除任务\n     * 3. 标记任务完成/未完成\n     * 4. 查看所有任务或按状态筛选\n     * 5. 清空所有任务\n     */\n    \n    // 任务存储数组，每个任务结构：{ id, title, completed }\n    let tasks = [];\n    \n    // 用于生成唯一ID的计数器\n    let nextId = 1;\n\n    /**\n     * 添加新任务\n     * @param {string} title - 任务标题\n     * @returns {Object|null} - 返回新创建的任务对象，如果添加失败则返回null\n     */\n    function addTask(title) {\n        // 参数校验：标题不能为空（去除首尾空格后不能是空字符串）\n        if (!title || typeof title !== \'string\' || title.trim() === \'\') {\n            console.error(\'添加任务失败：任务标题不能为空\');\n            return null;\n        }\n\n        const trimmedTitle = title.trim();\n\n        // 参数校验：标题不能重复（不区分大小写进行重复检查）\n        const isDuplicate = tasks.some(task => task.title.toLowerCase() === trimmedTitle.toLowerCase());\n        if (isDuplicate) {\n            console.error(`添加任务失败：任务标题“${trimmedTitle}”已存在`);\n            return null;\n        }\n\n        // 创建新任务对象\n        const newTask = {\n            id: nextId++,          // 使用自增ID确保唯一\n            title: trimmedTitle,\n            completed: false       // 默认为未完成\n        };\n\n        tasks.push(newTask);\n        console.log(`成功添加任务：${trimmedTitle} (ID: ${newTask.id})`);\n        return newTask;\n    }\n\n    /**\n     * 删除指定ID的任务\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 删除成功返回true，失败返回false\n     */\n    function deleteTask(id) {\n        // 查找要删除的任务索引\n        const taskIndex = tasks.findIndex(task => task.id === id);\n        \n        if (taskIndex === -1) {\n            console.error(`删除失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        const deletedTask = tasks[taskIndex];\n        tasks.splice(taskIndex, 1);\n        console.log(`成功删除任务：${deletedTask.title} (ID: ${id})`);\n        return true;\n    }\n\n    /**\n     * 标记任务的完成状态（切换完成/未完成）\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 操作成功返回true，失败返回false\n     */\n    function toggleComplete(id) {\n        const task = tasks.find(task => task.id === id);\n        \n        if (!task) {\n            console.error(`切换状态失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        // 切换完成状态\n        task.completed = !task.completed;\n        const status = task.completed ? \'已完成\' : \'未完成\';\n        console.log(`任务“${task.title}”已标记为${status}`);\n        return true;\n    }\n\n    /**\n     * 获取所有任务\n     * @returns {Array} - 任务数组的副本（避免外部直接修改内部数据）\n     */\n    function getAllTasks() {\n        // 返回副本以防止外部直接修改原数组\n        return [...tasks];\n    }\n\n    /**\n     * 根据完成状态筛选任务\n     * @param {boolean|null} status - true: 已完成, false: 未完成, null: 获取所有任务\n     * @returns {Array} - 筛选后的任务数组副本\n     */\n    function filterTasks(status) {\n        if (status === true) {\n            // 返回已完成的任务\n            return tasks.filter(task => task.completed === true);\n        } else if (status === false) {\n            // 返回未完成的任务\n            return tasks.filter(task => task.completed === false);\n        } else {\n            // 返回所有任务\n            return [...tasks];\n        }\n    }\n\n    /**\n     * 清空所有任务\n     * @returns {boolean} - 操作成功返回true\n     */\n    function clearAllTasks() {\n        const taskCount = tasks.length;\n        tasks = [];\n        console.log(`已清空所有任务 (共 ${taskCount} 个任务被清空)`);\n        return true;\n    }\n\n    /**\n     * 获取任务统计信息\n     * @returns {Object} - 包含任务总数、已完成数、未完成数\n     */\n    function getStats() {\n        const total = tasks.length;\n        const completed = tasks.filter(task => task.completed).length;\n        const pending = total - completed;\n        return { total, completed, pending };\n    }\n\n    /**\n     * 打印当前任务列表（用于控制台展示）\n     * @param {boolean|null} status - 可选筛选状态\n     */\n    function displayTasks(status = null) {\n        const filteredTasks = filterTasks(status);\n        \n        if (filteredTasks.length === 0) {\n            console.log(\'当前没有任务。\');\n            return;\n        }\n\n        console.log(\'================== 待办事项列表 ==================\');\n        filteredTasks.forEach(task => {\n            const statusSymbol = task.completed ? \'✓\' : \'○\';\n            const statusText = task.completed ? \'已完成\' : \'未完成\';\n            console.log(`${statusSymbol} [ID:${task.id}] ${task.title} (${statusText})`);\n        });\n        \n        const stats = getStats();\n        console.log(`总计: ${stats.total} | 已完成: ${stats.completed} | 未完成: ${stats.pending}`);\n        console.log(\'==================================================\');\n    }\n\n    // 返回公开API\n    return {\n        addTask,\n        deleteTask,\n        toggleComplete,\n        getAllTasks,\n        filterTasks,\n        clearAllTasks,\n        getStats,\n        displayTasks\n    };\n}\n\n// ==================== 测试代码 ====================\nconst list = todoList();\n\nconsole.log(\'---------- 测试：添加任务 ----------\');\nlist.addTask(\'学习JavaScript\');\nlist.addTask(\'完成项目报告\');\nlist.addTask(\'去健身房锻炼\');\nlist.addTask(\'\');                    // 测试空标题（应该失败）\nlist.addTask(\'学习JavaScript\');      // 测试重复标题（应该失败）\nlist.addTask(\'  学习JavaScript  \');  // 测试含空格的重复标题（应该失败）\n\nconsole.log(\'\\n---------- 测试：显示所有任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务完成 ----------\');\nlist.toggleComplete(1);  // 标记ID为1的任务完成\nlist.toggleComplete(2);  // 标记ID为2的任务完成\nlist.toggleComplete(99); // 测试不存在的ID\n\nconsole.log(\'\\n---------- 测试：显示所有任务（确认标记状态） ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务未完成 ----------\');\nlist.toggleComplete(1);  // 再次切换，变为未完成\n\nconsole.log(\'\\n---------- 测试：按状态筛选 ----------\');\nconsole.log(\'--- 已完成的任务 ---\');\nconsole.log(list.filterTasks(true));\nconsole.log(\'--- 未完成的任务 ---\');\nconsole.log(list.filterTasks(false));\nconsole.log(\'--- 所有任务 ---\');\nconsole.log(list.getAllTasks());\n\nconsole.log(\'\\n---------- 测试：删除任务 ----------\');\nlist.deleteTask(2);      // 删除ID为2的任务\nlist.deleteTask(99);     // 测试删除不存在的任务\n\nconsole.log(\'\\n---------- 测试：删除后显示任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：清空所有任务 ----------\');\nlist.clearAllTasks();\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 最终返回的API对象 ----------\');\nconsole.log(list);', '1b74bb3c27c0dae14acf169d7983b6805e78926c6c835ed24d6c06750d212f10', 222, 19, '2026-05-06 06:43:31');
INSERT INTO `code_snapshot` VALUES (3, 3, 'solution.js', 'function todoList() {\n    /**\n     * 待办事项列表应用\n     * 功能：\n     * 1. 添加任务（标题不能为空，不能重复）\n     * 2. 删除任务\n     * 3. 标记任务完成/未完成\n     * 4. 查看所有任务或按状态筛选\n     * 5. 清空所有任务\n     */\n    \n    // 任务存储数组，每个任务结构：{ id, title, completed }\n    let tasks = [];\n    \n    // 用于生成唯一ID的计数器\n    let nextId = 1;\n\n    /**\n     * 添加新任务\n     * @param {string} title - 任务标题\n     * @returns {Object|null} - 返回新创建的任务对象，如果添加失败则返回null\n     */\n    function addTask(title) {\n        // 参数校验：标题不能为空（去除首尾空格后不能是空字符串）\n        if (!title || typeof title !== \'string\' || title.trim() === \'\') {\n            console.error(\'添加任务失败：任务标题不能为空\');\n            return null;\n        }\n\n        const trimmedTitle = title.trim();\n\n        // 参数校验：标题不能重复（不区分大小写进行重复检查）\n        const isDuplicate = tasks.some(task => task.title.toLowerCase() === trimmedTitle.toLowerCase());\n        if (isDuplicate) {\n            console.error(`添加任务失败：任务标题“${trimmedTitle}”已存在`);\n            return null;\n        }\n\n        // 创建新任务对象\n        const newTask = {\n            id: nextId++,          // 使用自增ID确保唯一\n            title: trimmedTitle,\n            completed: false       // 默认为未完成\n        };\n\n        tasks.push(newTask);\n        console.log(`成功添加任务：${trimmedTitle} (ID: ${newTask.id})`);\n        return newTask;\n    }\n\n    /**\n     * 删除指定ID的任务\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 删除成功返回true，失败返回false\n     */\n    function deleteTask(id) {\n        // 查找要删除的任务索引\n        const taskIndex = tasks.findIndex(task => task.id === id);\n        \n        if (taskIndex === -1) {\n            console.error(`删除失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        const deletedTask = tasks[taskIndex];\n        tasks.splice(taskIndex, 1);\n        console.log(`成功删除任务：${deletedTask.title} (ID: ${id})`);\n        return true;\n    }\n\n    /**\n     * 标记任务的完成状态（切换完成/未完成）\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 操作成功返回true，失败返回false\n     */\n    function toggleComplete(id) {\n        const task = tasks.find(task => task.id === id);\n        \n        if (!task) {\n            console.error(`切换状态失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        // 切换完成状态\n        task.completed = !task.completed;\n        const status = task.completed ? \'已完成\' : \'未完成\';\n        console.log(`任务“${task.title}”已标记为${status}`);\n        return true;\n    }\n\n    /**\n     * 获取所有任务\n     * @returns {Array} - 任务数组的副本（避免外部直接修改内部数据）\n     */\n    function getAllTasks() {\n        // 返回副本以防止外部直接修改原数组\n        return [...tasks];\n    }\n\n    /**\n     * 根据完成状态筛选任务\n     * @param {boolean|null} status - true: 已完成, false: 未完成, null: 获取所有任务\n     * @returns {Array} - 筛选后的任务数组副本\n     */\n    function filterTasks(status) {\n        if (status === true) {\n            // 返回已完成的任务\n            return tasks.filter(task => task.completed === true);\n        } else if (status === false) {\n            // 返回未完成的任务\n            return tasks.filter(task => task.completed === false);\n        } else {\n            // 返回所有任务\n            return [...tasks];\n        }\n    }\n\n    /**\n     * 清空所有任务\n     * @returns {boolean} - 操作成功返回true\n     */\n    function clearAllTasks() {\n        const taskCount = tasks.length;\n        tasks = [];\n        console.log(`已清空所有任务 (共 ${taskCount} 个任务被清空)`);\n        return true;\n    }\n\n    /**\n     * 获取任务统计信息\n     * @returns {Object} - 包含任务总数、已完成数、未完成数\n     */\n    function getStats() {\n        const total = tasks.length;\n        const completed = tasks.filter(task => task.completed).length;\n        const pending = total - completed;\n        return { total, completed, pending };\n    }\n\n    /**\n     * 打印当前任务列表（用于控制台展示）\n     * @param {boolean|null} status - 可选筛选状态\n     */\n    function displayTasks(status = null) {\n        const filteredTasks = filterTasks(status);\n        \n        if (filteredTasks.length === 0) {\n            console.log(\'当前没有任务。\');\n            return;\n        }\n\n        console.log(\'================== 待办事项列表 ==================\');\n        filteredTasks.forEach(task => {\n            const statusSymbol = task.completed ? \'✓\' : \'○\';\n            const statusText = task.completed ? \'已完成\' : \'未完成\';\n            console.log(`${statusSymbol} [ID:${task.id}] ${task.title} (${statusText})`);\n        });\n        \n        const stats = getStats();\n        console.log(`总计: ${stats.total} | 已完成: ${stats.completed} | 未完成: ${stats.pending}`);\n        console.log(\'==================================================\');\n    }\n\n    // 返回公开API\n    return {\n        addTask,\n        deleteTask,\n        toggleComplete,\n        getAllTasks,\n        filterTasks,\n        clearAllTasks,\n        getStats,\n        displayTasks\n    };\n}\n\n// ==================== 测试代码 ====================\nconst list = todoList();\n\nconsole.log(\'---------- 测试：添加任务 ----------\');\nlist.addTask(\'学习JavaScript\');\nlist.addTask(\'完成项目报告\');\nlist.addTask(\'去健身房锻炼\');\nlist.addTask(\'\');                    // 测试空标题（应该失败）\nlist.addTask(\'学习JavaScript\');      // 测试重复标题（应该失败）\nlist.addTask(\'  学习JavaScript  \');  // 测试含空格的重复标题（应该失败）\n\nconsole.log(\'\\n---------- 测试：显示所有任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务完成 ----------\');\nlist.toggleComplete(1);  // 标记ID为1的任务完成\nlist.toggleComplete(2);  // 标记ID为2的任务完成\nlist.toggleComplete(99); // 测试不存在的ID\n\nconsole.log(\'\\n---------- 测试：显示所有任务（确认标记状态） ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务未完成 ----------\');\nlist.toggleComplete(1);  // 再次切换，变为未完成\n\nconsole.log(\'\\n---------- 测试：按状态筛选 ----------\');\nconsole.log(\'--- 已完成的任务 ---\');\nconsole.log(list.filterTasks(true));\nconsole.log(\'--- 未完成的任务 ---\');\nconsole.log(list.filterTasks(false));\nconsole.log(\'--- 所有任务 ---\');\nconsole.log(list.getAllTasks());\n\nconsole.log(\'\\n---------- 测试：删除任务 ----------\');\nlist.deleteTask(2);      // 删除ID为2的任务\nlist.deleteTask(99);     // 测试删除不存在的任务\n\nconsole.log(\'\\n---------- 测试：删除后显示任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：清空所有任务 ----------\');\nlist.clearAllTasks();\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 最终返回的API对象 ----------\');\nconsole.log(list);', '1b74bb3c27c0dae14acf169d7983b6805e78926c6c835ed24d6c06750d212f10', 222, 19, '2026-05-06 06:49:58');
INSERT INTO `code_snapshot` VALUES (4, 4, 'solution.js', 'function todoList() {\n    /**\n     * 待办事项列表应用\n     * 功能：\n     * 1. 添加任务（标题不能为空，不能重复）\n     * 2. 删除任务\n     * 3. 标记任务完成/未完成\n     * 4. 查看所有任务或按状态筛选\n     * 5. 清空所有任务\n     */\n    \n    // 任务存储数组，每个任务结构：{ id, title, completed }\n    let tasks = [];\n    \n    // 用于生成唯一ID的计数器\n    let nextId = 1;\n\n    /**\n     * 添加新任务\n     * @param {string} title - 任务标题\n     * @returns {Object|null} - 返回新创建的任务对象，如果添加失败则返回null\n     */\n    function addTask(title) {\n        // 参数校验：标题不能为空（去除首尾空格后不能是空字符串）\n        if (!title || typeof title !== \'string\' || title.trim() === \'\') {\n            console.error(\'添加任务失败：任务标题不能为空\');\n            return null;\n        }\n\n        const trimmedTitle = title.trim();\n\n        // 参数校验：标题不能重复（不区分大小写进行重复检查）\n        const isDuplicate = tasks.some(task => task.title.toLowerCase() === trimmedTitle.toLowerCase());\n        if (isDuplicate) {\n            console.error(`添加任务失败：任务标题“${trimmedTitle}”已存在`);\n            return null;\n        }\n\n        // 创建新任务对象\n        const newTask = {\n            id: nextId++,          // 使用自增ID确保唯一\n            title: trimmedTitle,\n            completed: false       // 默认为未完成\n        };\n\n        tasks.push(newTask);\n        console.log(`成功添加任务：${trimmedTitle} (ID: ${newTask.id})`);\n        return newTask;\n    }\n\n    /**\n     * 删除指定ID的任务\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 删除成功返回true，失败返回false\n     */\n    function deleteTask(id) {\n        // 查找要删除的任务索引\n        const taskIndex = tasks.findIndex(task => task.id === id);\n        \n        if (taskIndex === -1) {\n            console.error(`删除失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        const deletedTask = tasks[taskIndex];\n        tasks.splice(taskIndex, 1);\n        console.log(`成功删除任务：${deletedTask.title} (ID: ${id})`);\n        return true;\n    }\n\n    /**\n     * 标记任务的完成状态（切换完成/未完成）\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 操作成功返回true，失败返回false\n     */\n    function toggleComplete(id) {\n        const task = tasks.find(task => task.id === id);\n        \n        if (!task) {\n            console.error(`切换状态失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        // 切换完成状态\n        task.completed = !task.completed;\n        const status = task.completed ? \'已完成\' : \'未完成\';\n        console.log(`任务“${task.title}”已标记为${status}`);\n        return true;\n    }\n\n    /**\n     * 获取所有任务\n     * @returns {Array} - 任务数组的副本（避免外部直接修改内部数据）\n     */\n    function getAllTasks() {\n        // 返回副本以防止外部直接修改原数组\n        return [...tasks];\n    }\n\n    /**\n     * 根据完成状态筛选任务\n     * @param {boolean|null} status - true: 已完成, false: 未完成, null: 获取所有任务\n     * @returns {Array} - 筛选后的任务数组副本\n     */\n    function filterTasks(status) {\n        if (status === true) {\n            // 返回已完成的任务\n            return tasks.filter(task => task.completed === true);\n        } else if (status === false) {\n            // 返回未完成的任务\n            return tasks.filter(task => task.completed === false);\n        } else {\n            // 返回所有任务\n            return [...tasks];\n        }\n    }\n\n    /**\n     * 清空所有任务\n     * @returns {boolean} - 操作成功返回true\n     */\n    function clearAllTasks() {\n        const taskCount = tasks.length;\n        tasks = [];\n        console.log(`已清空所有任务 (共 ${taskCount} 个任务被清空)`);\n        return true;\n    }\n\n    /**\n     * 获取任务统计信息\n     * @returns {Object} - 包含任务总数、已完成数、未完成数\n     */\n    function getStats() {\n        const total = tasks.length;\n        const completed = tasks.filter(task => task.completed).length;\n        const pending = total - completed;\n        return { total, completed, pending };\n    }\n\n    /**\n     * 打印当前任务列表（用于控制台展示）\n     * @param {boolean|null} status - 可选筛选状态\n     */\n    function displayTasks(status = null) {\n        const filteredTasks = filterTasks(status);\n        \n        if (filteredTasks.length === 0) {\n            console.log(\'当前没有任务。\');\n            return;\n        }\n\n        console.log(\'================== 待办事项列表 ==================\');\n        filteredTasks.forEach(task => {\n            const statusSymbol = task.completed ? \'✓\' : \'○\';\n            const statusText = task.completed ? \'已完成\' : \'未完成\';\n            console.log(`${statusSymbol} [ID:${task.id}] ${task.title} (${statusText})`);\n        });\n        \n        const stats = getStats();\n        console.log(`总计: ${stats.total} | 已完成: ${stats.completed} | 未完成: ${stats.pending}`);\n        console.log(\'==================================================\');\n    }\n\n    // 返回公开API\n    return {\n        addTask,\n        deleteTask,\n        toggleComplete,\n        getAllTasks,\n        filterTasks,\n        clearAllTasks,\n        getStats,\n        displayTasks\n    };\n}\n\n// ==================== 测试代码 ====================\nconst list = todoList();\n\nconsole.log(\'---------- 测试：添加任务 ----------\');\nlist.addTask(\'学习JavaScript\');\nlist.addTask(\'完成项目报告\');\nlist.addTask(\'去健身房锻炼\');\nlist.addTask(\'\');                    // 测试空标题（应该失败）\nlist.addTask(\'学习JavaScript\');      // 测试重复标题（应该失败）\nlist.addTask(\'  学习JavaScript  \');  // 测试含空格的重复标题（应该失败）\n\nconsole.log(\'\\n---------- 测试：显示所有任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务完成 ----------\');\nlist.toggleComplete(1);  // 标记ID为1的任务完成\nlist.toggleComplete(2);  // 标记ID为2的任务完成\nlist.toggleComplete(99); // 测试不存在的ID\n\nconsole.log(\'\\n---------- 测试：显示所有任务（确认标记状态） ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务未完成 ----------\');\nlist.toggleComplete(1);  // 再次切换，变为未完成\n\nconsole.log(\'\\n---------- 测试：按状态筛选 ----------\');\nconsole.log(\'--- 已完成的任务 ---\');\nconsole.log(list.filterTasks(true));\nconsole.log(\'--- 未完成的任务 ---\');\nconsole.log(list.filterTasks(false));\nconsole.log(\'--- 所有任务 ---\');\nconsole.log(list.getAllTasks());\n\nconsole.log(\'\\n---------- 测试：删除任务 ----------\');\nlist.deleteTask(2);      // 删除ID为2的任务\nlist.deleteTask(99);     // 测试删除不存在的任务\n\nconsole.log(\'\\n---------- 测试：删除后显示任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：清空所有任务 ----------\');\nlist.clearAllTasks();\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 最终返回的API对象 ----------\');\nconsole.log(list);', '1b74bb3c27c0dae14acf169d7983b6805e78926c6c835ed24d6c06750d212f10', 222, 19, '2026-05-06 06:55:06');
INSERT INTO `code_snapshot` VALUES (5, 5, 'solution.js', 'function todoList() {\n    /**\n     * 待办事项列表应用\n     * 功能：\n     * 1. 添加任务（标题不能为空，不能重复）\n     * 2. 删除任务\n     * 3. 标记任务完成/未完成\n     * 4. 查看所有任务或按状态筛选\n     * 5. 清空所有任务\n     */\n    \n    // 任务存储数组，每个任务结构：{ id, title, completed }\n    let tasks = [];\n    \n    // 用于生成唯一ID的计数器\n    let nextId = 1;\n\n    /**\n     * 添加新任务\n     * @param {string} title - 任务标题\n     * @returns {Object|null} - 返回新创建的任务对象，如果添加失败则返回null\n     */\n    function addTask(title) {\n        // 参数校验：标题不能为空（去除首尾空格后不能是空字符串）\n        if (!title || typeof title !== \'string\' || title.trim() === \'\') {\n            console.error(\'添加任务失败：任务标题不能为空\');\n            return null;\n        }\n\n        const trimmedTitle = title.trim();\n\n        // 参数校验：标题不能重复（不区分大小写进行重复检查）\n        const isDuplicate = tasks.some(task => task.title.toLowerCase() === trimmedTitle.toLowerCase());\n        if (isDuplicate) {\n            console.error(`添加任务失败：任务标题“${trimmedTitle}”已存在`);\n            return null;\n        }\n\n        // 创建新任务对象\n        const newTask = {\n            id: nextId++,          // 使用自增ID确保唯一\n            title: trimmedTitle,\n            completed: false       // 默认为未完成\n        };\n\n        tasks.push(newTask);\n        console.log(`成功添加任务：${trimmedTitle} (ID: ${newTask.id})`);\n        return newTask;\n    }\n\n    /**\n     * 删除指定ID的任务\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 删除成功返回true，失败返回false\n     */\n    function deleteTask(id) {\n        // 查找要删除的任务索引\n        const taskIndex = tasks.findIndex(task => task.id === id);\n        \n        if (taskIndex === -1) {\n            console.error(`删除失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        const deletedTask = tasks[taskIndex];\n        tasks.splice(taskIndex, 1);\n        console.log(`成功删除任务：${deletedTask.title} (ID: ${id})`);\n        return true;\n    }\n\n    /**\n     * 标记任务的完成状态（切换完成/未完成）\n     * @param {number} id - 任务ID\n     * @returns {boolean} - 操作成功返回true，失败返回false\n     */\n    function toggleComplete(id) {\n        const task = tasks.find(task => task.id === id);\n        \n        if (!task) {\n            console.error(`切换状态失败：未找到ID为 ${id} 的任务`);\n            return false;\n        }\n\n        // 切换完成状态\n        task.completed = !task.completed;\n        const status = task.completed ? \'已完成\' : \'未完成\';\n        console.log(`任务“${task.title}”已标记为${status}`);\n        return true;\n    }\n\n    /**\n     * 获取所有任务\n     * @returns {Array} - 任务数组的副本（避免外部直接修改内部数据）\n     */\n    function getAllTasks() {\n        // 返回副本以防止外部直接修改原数组\n        return [...tasks];\n    }\n\n    /**\n     * 根据完成状态筛选任务\n     * @param {boolean|null} status - true: 已完成, false: 未完成, null: 获取所有任务\n     * @returns {Array} - 筛选后的任务数组副本\n     */\n    function filterTasks(status) {\n        if (status === true) {\n            // 返回已完成的任务\n            return tasks.filter(task => task.completed === true);\n        } else if (status === false) {\n            // 返回未完成的任务\n            return tasks.filter(task => task.completed === false);\n        } else {\n            // 返回所有任务\n            return [...tasks];\n        }\n    }\n\n    /**\n     * 清空所有任务\n     * @returns {boolean} - 操作成功返回true\n     */\n    function clearAllTasks() {\n        const taskCount = tasks.length;\n        tasks = [];\n        console.log(`已清空所有任务 (共 ${taskCount} 个任务被清空)`);\n        return true;\n    }\n\n    /**\n     * 获取任务统计信息\n     * @returns {Object} - 包含任务总数、已完成数、未完成数\n     */\n    function getStats() {\n        const total = tasks.length;\n        const completed = tasks.filter(task => task.completed).length;\n        const pending = total - completed;\n        return { total, completed, pending };\n    }\n\n    /**\n     * 打印当前任务列表（用于控制台展示）\n     * @param {boolean|null} status - 可选筛选状态\n     */\n    function displayTasks(status = null) {\n        const filteredTasks = filterTasks(status);\n        \n        if (filteredTasks.length === 0) {\n            console.log(\'当前没有任务。\');\n            return;\n        }\n\n        console.log(\'================== 待办事项列表 ==================\');\n        filteredTasks.forEach(task => {\n            const statusSymbol = task.completed ? \'✓\' : \'○\';\n            const statusText = task.completed ? \'已完成\' : \'未完成\';\n            console.log(`${statusSymbol} [ID:${task.id}] ${task.title} (${statusText})`);\n        });\n        \n        const stats = getStats();\n        console.log(`总计: ${stats.total} | 已完成: ${stats.completed} | 未完成: ${stats.pending}`);\n        console.log(\'==================================================\');\n    }\n\n    // 返回公开API\n    return {\n        addTask,\n        deleteTask,\n        toggleComplete,\n        getAllTasks,\n        filterTasks,\n        clearAllTasks,\n        getStats,\n        displayTasks\n    };\n}\n\n// ==================== 测试代码 ====================\nconst list = todoList();\n\nconsole.log(\'---------- 测试：添加任务 ----------\');\nlist.addTask(\'学习JavaScript\');\nlist.addTask(\'完成项目报告\');\nlist.addTask(\'去健身房锻炼\');\nlist.addTask(\'\');                    // 测试空标题（应该失败）\nlist.addTask(\'学习JavaScript\');      // 测试重复标题（应该失败）\nlist.addTask(\'  学习JavaScript  \');  // 测试含空格的重复标题（应该失败）\n\nconsole.log(\'\\n---------- 测试：显示所有任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务完成 ----------\');\nlist.toggleComplete(1);  // 标记ID为1的任务完成\nlist.toggleComplete(2);  // 标记ID为2的任务完成\nlist.toggleComplete(99); // 测试不存在的ID\n\nconsole.log(\'\\n---------- 测试：显示所有任务（确认标记状态） ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：标记任务未完成 ----------\');\nlist.toggleComplete(1);  // 再次切换，变为未完成\n\nconsole.log(\'\\n---------- 测试：按状态筛选 ----------\');\nconsole.log(\'--- 已完成的任务 ---\');\nconsole.log(list.filterTasks(true));\nconsole.log(\'--- 未完成的任务 ---\');\nconsole.log(list.filterTasks(false));\nconsole.log(\'--- 所有任务 ---\');\nconsole.log(list.getAllTasks());\n\nconsole.log(\'\\n---------- 测试：删除任务 ----------\');\nlist.deleteTask(2);      // 删除ID为2的任务\nlist.deleteTask(99);     // 测试删除不存在的任务\n\nconsole.log(\'\\n---------- 测试：删除后显示任务 ----------\');\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 测试：清空所有任务 ----------\');\nlist.clearAllTasks();\nlist.displayTasks();\n\nconsole.log(\'\\n---------- 最终返回的API对象 ----------\');\nconsole.log(list);', '1b74bb3c27c0dae14acf169d7983b6805e78926c6c835ed24d6c06750d212f10', 222, 19, '2026-05-06 07:03:43');

-- ----------------------------
-- Table structure for coding_session
-- ----------------------------
DROP TABLE IF EXISTS `coding_session`;
CREATE TABLE `coding_session`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `problem_id` bigint NOT NULL,
  `session_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'IN_PROGRESS',
  `start_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `end_time` timestamp NULL DEFAULT NULL,
  `duration_seconds` int NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `session_id`(`session_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `problem_id`(`problem_id` ASC) USING BTREE,
  CONSTRAINT `coding_session_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `coding_session_ibfk_2` FOREIGN KEY (`problem_id`) REFERENCES `problem` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of coding_session
-- ----------------------------
INSERT INTO `coding_session` VALUES (1, 1, 1, NULL, 'IN_PROGRESS', '2026-05-06 06:31:46', NULL, 0);
INSERT INTO `coding_session` VALUES (2, 5, 1, NULL, 'IN_PROGRESS', '2026-05-06 06:41:00', NULL, 0);
INSERT INTO `coding_session` VALUES (3, 5, 1, NULL, 'IN_PROGRESS', '2026-05-06 06:49:45', NULL, 0);
INSERT INTO `coding_session` VALUES (4, 5, 1, NULL, 'EVALUATED', '2026-05-06 06:54:58', NULL, 0);
INSERT INTO `coding_session` VALUES (5, 5, 1, NULL, 'EVALUATED', '2026-05-06 07:03:28', NULL, 0);

-- ----------------------------
-- Table structure for dimension_score
-- ----------------------------
DROP TABLE IF EXISTS `dimension_score`;
CREATE TABLE `dimension_score`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `report_id` bigint NOT NULL,
  `dimension_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `weight` decimal(3, 2) NOT NULL,
  `score` decimal(5, 2) NOT NULL,
  `max_score` decimal(5, 2) NULL DEFAULT 100.00,
  `indicator_scores` json NULL,
  `ai_comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `report_id`(`report_id` ASC) USING BTREE,
  CONSTRAINT `dimension_score_ibfk_1` FOREIGN KEY (`report_id`) REFERENCES `evaluation_report` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dimension_score
-- ----------------------------
INSERT INTO `dimension_score` VALUES (1, 2, 'CODE_STANDARDS', 0.20, 96.00, 100.00, '{\"format\": 90.0, \"naming\": 100.0, \"comments\": 90.0, \"indentation\": 90.0, \"semantic_html\": 80.0}', 'Code style is consistent.', '2026-05-06 06:58:29');
INSERT INTO `dimension_score` VALUES (2, 2, 'LOGICAL_COMPLETENESS', 0.25, 100.00, 100.00, '{\"control_flow\": 72.0, \"executability\": 85.0, \"boundary_handling\": 70.0, \"output_correctness\": 70.0, \"requirement_coverage\": 75.0}', 'Logic completeness needs validation against requirements.', '2026-05-06 06:58:29');
INSERT INTO `dimension_score` VALUES (3, 2, 'DEBUGGING', 0.20, 95.00, 100.00, '{\"fix_rationality\": 60.0, \"debugging_tools_usage\": 55.0, \"error_discovery_speed\": 85.0, \"error_type_progression\": 65.0, \"error_location_accuracy\": 60.0}', 'Increase use of debugging tools.', '2026-05-06 06:58:29');
INSERT INTO `dimension_score` VALUES (4, 2, 'CODING_EFFICIENCY', 0.15, 96.00, 100.00, '{\"reuse\": 70.0, \"rhythm\": 85.0, \"output_rate\": 60.0, \"active_time_ratio\": 100.0, \"autocomplete_usage\": 75.0}', 'Reduce idle gaps to improve efficiency.', '2026-05-06 06:58:29');
INSERT INTO `dimension_score` VALUES (5, 2, 'ITERATION_OPTIMIZATION', 0.20, 92.00, 100.00, '{\"refactor\": 55.0, \"modularity\": 68.0, \"performance\": 65.0, \"readability\": 70.0, \"final_quality\": 60.0}', 'More iterative refinement is recommended.', '2026-05-06 06:58:29');
INSERT INTO `dimension_score` VALUES (6, 3, 'CODE_STANDARDS', 0.20, 90.00, 100.00, '{\"format\": 90.0, \"naming\": 100.0, \"comments\": 90.0, \"indentation\": 90.0, \"semantic_html\": 80.0}', 'Code style is consistent.', '2026-05-06 07:04:39');
INSERT INTO `dimension_score` VALUES (7, 3, 'LOGICAL_COMPLETENESS', 0.25, 74.40, 100.00, '{\"control_flow\": 72.0, \"executability\": 85.0, \"boundary_handling\": 70.0, \"output_correctness\": 70.0, \"requirement_coverage\": 75.0}', 'Logic completeness needs validation against requirements.', '2026-05-06 07:04:39');
INSERT INTO `dimension_score` VALUES (8, 3, 'DEBUGGING', 0.20, 65.00, 100.00, '{\"fix_rationality\": 60.0, \"debugging_tools_usage\": 55.0, \"error_discovery_speed\": 85.0, \"error_type_progression\": 65.0, \"error_location_accuracy\": 60.0}', 'Increase use of debugging tools.', '2026-05-06 07:04:39');
INSERT INTO `dimension_score` VALUES (9, 3, 'CODING_EFFICIENCY', 0.15, 78.00, 100.00, '{\"reuse\": 70.0, \"rhythm\": 85.0, \"output_rate\": 60.0, \"active_time_ratio\": 100.0, \"autocomplete_usage\": 75.0}', 'Reduce idle gaps to improve efficiency.', '2026-05-06 07:04:39');
INSERT INTO `dimension_score` VALUES (10, 3, 'ITERATION_OPTIMIZATION', 0.20, 63.60, 100.00, '{\"refactor\": 55.0, \"modularity\": 68.0, \"performance\": 65.0, \"readability\": 70.0, \"final_quality\": 60.0}', 'More iterative refinement is recommended.', '2026-05-06 07:04:39');

-- ----------------------------
-- Table structure for evaluation_dimension
-- ----------------------------
DROP TABLE IF EXISTS `evaluation_dimension`;
CREATE TABLE `evaluation_dimension`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `weight` decimal(3, 2) NOT NULL DEFAULT 0.20,
  `enabled` tinyint(1) NULL DEFAULT 1,
  `sort_order` int NULL DEFAULT 0,
  `prompt_template_id` bigint NULL DEFAULT NULL,
  `scoring_rules` json NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluation_dimension
-- ----------------------------
INSERT INTO `evaluation_dimension` VALUES (1, 'CODE_STANDARDS', '代码规范', '命名规范性、缩进一致性、注释完整性、代码格式整洁度、HTML语义化', 0.20, 1, 1, NULL, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `evaluation_dimension` VALUES (2, 'LOGICAL_COMPLETENESS', '逻辑完整性', '需求覆盖度、边界条件处理、控制流合理性、返回值正确性、代码可执行性', 0.25, 1, 2, NULL, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `evaluation_dimension` VALUES (3, 'DEBUGGING', '调试纠错', '错误发现速度、错误定位准确性、修复方案合理性、调试手段使用、错误类型覆盖', 0.20, 1, 3, NULL, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `evaluation_dimension` VALUES (4, 'CODING_EFFICIENCY', '编写效率', '有效编码时间比、代码产出速率、编码节奏稳定性、代码复用意识、自动补全利用率', 0.15, 1, 4, NULL, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `evaluation_dimension` VALUES (5, 'ITERATION_OPTIMIZATION', '迭代优化', '重构次数与质量、性能优化意识、可读性提升、模块化程度、最终代码质量', 0.20, 1, 5, NULL, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');

-- ----------------------------
-- Table structure for evaluation_report
-- ----------------------------
DROP TABLE IF EXISTS `evaluation_report`;
CREATE TABLE `evaluation_report`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `total_score` decimal(5, 2) NULL DEFAULT NULL,
  `dimension_scores` json NULL,
  `feedback_summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `session_id`(`session_id` ASC) USING BTREE,
  INDEX `idx_user_created`(`user_id` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `evaluation_report_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `coding_session` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `evaluation_report_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluation_report
-- ----------------------------
INSERT INTO `evaluation_report` VALUES (1, 3, 5, 96.00, '[{\"code\": \"CODE_STANDARDS\", \"name\": \"代码规范\", \"score\": 96.0, \"weight\": 0.2, \"comment\": \"Code style is consistent.\", \"indicators\": {\"format\": 90.0, \"naming\": 100.0, \"comments\": 90.0, \"indentation\": 90.0, \"semantic_html\": 80.0}}, {\"code\": \"LOGICAL_COMPLETENESS\", \"name\": \"逻辑完整性\", \"score\": 100.0, \"weight\": 0.25, \"comment\": \"Logic completeness needs validation against requirements.\", \"indicators\": {\"control_flow\": 72.0, \"executability\": 85.0, \"boundary_handling\": 70.0, \"output_correctness\": 70.0, \"requirement_coverage\": 75.0}}, {\"code\": \"DEBUGGING\", \"name\": \"调试纠错\", \"score\": 95.0, \"weight\": 0.2, \"comment\": \"Increase use of debugging tools.\", \"indicators\": {\"fix_rationality\": 60.0, \"debugging_tools_usage\": 55.0, \"error_discovery_speed\": 85.0, \"error_type_progression\": 65.0, \"error_location_accuracy\": 60.0}}, {\"code\": \"CODING_EFFICIENCY\", \"name\": \"编写效率\", \"score\": 96.0, \"weight\": 0.15, \"comment\": \"Reduce idle gaps to improve efficiency.\", \"indicators\": {\"reuse\": 70.0, \"rhythm\": 85.0, \"output_rate\": 60.0, \"active_time_ratio\": 100.0, \"autocomplete_usage\": 75.0}}, {\"code\": \"ITERATION_OPTIMIZATION\", \"name\": \"迭代优化\", \"score\": 92.0, \"weight\": 0.2, \"comment\": \"More iterative refinement is recommended.\", \"indicators\": {\"refactor\": 55.0, \"modularity\": 68.0, \"performance\": 65.0, \"readability\": 70.0, \"final_quality\": 60.0}}]', '📊 评估报告\n\n总体评价：优秀！您的代码质量非常高。\n\n【代码规范】 得分：96.0/100\n  评价：Code style is consistent.\n  ✅ 表现良好\n\n【逻辑完整性】 得分：100.0/100\n  评价：Logic completeness needs validation against requirements.\n  ✅ 表现良好\n\n【调试纠错】 得分：95.0/100\n  评价：Increase use of debugging tools.\n  ✅ 表现良好\n\n【编写效率】 得分：96.0/100\n  评价：Reduce idle gaps to improve efficiency.\n  ✅ 表现良好\n\n【迭代优化】 得分：92.0/100\n  评价：More iterative refinement is recommended.\n  ✅ 表现良好\n\n💪 继续努力，相信您会越做越好！', '2026-05-06 06:52:31');
INSERT INTO `evaluation_report` VALUES (2, 4, 5, 96.00, '[{\"code\": \"CODE_STANDARDS\", \"name\": \"代码规范\", \"score\": 96.0, \"weight\": 0.2, \"comment\": \"Code style is consistent.\", \"indicators\": {\"format\": 90.0, \"naming\": 100.0, \"comments\": 90.0, \"indentation\": 90.0, \"semantic_html\": 80.0}}, {\"code\": \"LOGICAL_COMPLETENESS\", \"name\": \"逻辑完整性\", \"score\": 100.0, \"weight\": 0.25, \"comment\": \"Logic completeness needs validation against requirements.\", \"indicators\": {\"control_flow\": 72.0, \"executability\": 85.0, \"boundary_handling\": 70.0, \"output_correctness\": 70.0, \"requirement_coverage\": 75.0}}, {\"code\": \"DEBUGGING\", \"name\": \"调试纠错\", \"score\": 95.0, \"weight\": 0.2, \"comment\": \"Increase use of debugging tools.\", \"indicators\": {\"fix_rationality\": 60.0, \"debugging_tools_usage\": 55.0, \"error_discovery_speed\": 85.0, \"error_type_progression\": 65.0, \"error_location_accuracy\": 60.0}}, {\"code\": \"CODING_EFFICIENCY\", \"name\": \"编写效率\", \"score\": 96.0, \"weight\": 0.15, \"comment\": \"Reduce idle gaps to improve efficiency.\", \"indicators\": {\"reuse\": 70.0, \"rhythm\": 85.0, \"output_rate\": 60.0, \"active_time_ratio\": 100.0, \"autocomplete_usage\": 75.0}}, {\"code\": \"ITERATION_OPTIMIZATION\", \"name\": \"迭代优化\", \"score\": 92.0, \"weight\": 0.2, \"comment\": \"More iterative refinement is recommended.\", \"indicators\": {\"refactor\": 55.0, \"modularity\": 68.0, \"performance\": 65.0, \"readability\": 70.0, \"final_quality\": 60.0}}]', '📊 评估报告\n\n总体评价：优秀！您的代码质量非常高。\n\n【代码规范】 得分：96.0/100\n  评价：Code style is consistent.\n  ✅ 表现良好\n\n【逻辑完整性】 得分：100.0/100\n  评价：Logic completeness needs validation against requirements.\n  ✅ 表现良好\n\n【调试纠错】 得分：95.0/100\n  评价：Increase use of debugging tools.\n  ✅ 表现良好\n\n【编写效率】 得分：96.0/100\n  评价：Reduce idle gaps to improve efficiency.\n  ✅ 表现良好\n\n【迭代优化】 得分：92.0/100\n  评价：More iterative refinement is recommended.\n  ✅ 表现良好\n\n💪 继续努力，相信您会越做越好！', '2026-05-06 06:58:29');
INSERT INTO `evaluation_report` VALUES (3, 5, 5, 74.02, '[{\"code\": \"CODE_STANDARDS\", \"name\": \"代码规范\", \"score\": 90.0, \"weight\": 0.2, \"comment\": \"Code style is consistent.\", \"indicators\": {\"format\": 90.0, \"naming\": 100.0, \"comments\": 90.0, \"indentation\": 90.0, \"semantic_html\": 80.0}}, {\"code\": \"LOGICAL_COMPLETENESS\", \"name\": \"逻辑完整性\", \"score\": 74.4, \"weight\": 0.25, \"comment\": \"Logic completeness needs validation against requirements.\", \"indicators\": {\"control_flow\": 72.0, \"executability\": 85.0, \"boundary_handling\": 70.0, \"output_correctness\": 70.0, \"requirement_coverage\": 75.0}}, {\"code\": \"DEBUGGING\", \"name\": \"调试纠错\", \"score\": 65.0, \"weight\": 0.2, \"comment\": \"Increase use of debugging tools.\", \"indicators\": {\"fix_rationality\": 60.0, \"debugging_tools_usage\": 55.0, \"error_discovery_speed\": 85.0, \"error_type_progression\": 65.0, \"error_location_accuracy\": 60.0}}, {\"code\": \"CODING_EFFICIENCY\", \"name\": \"编写效率\", \"score\": 78.0, \"weight\": 0.15, \"comment\": \"Reduce idle gaps to improve efficiency.\", \"indicators\": {\"reuse\": 70.0, \"rhythm\": 85.0, \"output_rate\": 60.0, \"active_time_ratio\": 100.0, \"autocomplete_usage\": 75.0}}, {\"code\": \"ITERATION_OPTIMIZATION\", \"name\": \"迭代优化\", \"score\": 63.6, \"weight\": 0.2, \"comment\": \"More iterative refinement is recommended.\", \"indicators\": {\"refactor\": 55.0, \"modularity\": 68.0, \"performance\": 65.0, \"readability\": 70.0, \"final_quality\": 60.0}}]', '📊 评估报告\n\n总体评价：中等。您的代码基本符合要求，但需要改进。\n\n💪 继续努力，相信您会越做越好！', '2026-05-06 07:04:39');

-- ----------------------------
-- Table structure for problem
-- ----------------------------
DROP TABLE IF EXISTS `problem`;
CREATE TABLE `problem`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `difficulty` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'Medium',
  `language` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'JavaScript',
  `starter_code` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `test_cases` json NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of problem
-- ----------------------------
INSERT INTO `problem` VALUES (1, '构建一个简单的待办事项列表', '请实现一个待办事项列表应用，要求：\n\n1. 能够添加任务（标题不能为空，不能重复）\n2. 能够删除任务\n3. 能够标记任务完成/未完成\n4. 能够查看所有任务或按状态筛选\n5. 能够清空所有任务\n\n要求使用 JavaScript 实现，代码要有良好的注释和命名规范。', 'Easy', 'JavaScript', '// 请在这里实现你的待办事项列表应用\nfunction todoList() {\n  // 你的代码\n}\n', NULL, '2026-05-06 14:27:11');

-- ----------------------------
-- Table structure for problem_annotation
-- ----------------------------
DROP TABLE IF EXISTS `problem_annotation`;
CREATE TABLE `problem_annotation`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `report_id` bigint NOT NULL,
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `line_start` int NULL DEFAULT NULL,
  `line_end` int NULL DEFAULT NULL,
  `dimension_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `severity` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'GENERAL',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `suggestion` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `report_id`(`report_id` ASC) USING BTREE,
  CONSTRAINT `problem_annotation_ibfk_1` FOREIGN KEY (`report_id`) REFERENCES `evaluation_report` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of problem_annotation
-- ----------------------------

-- ----------------------------
-- Table structure for prompt_template
-- ----------------------------
DROP TABLE IF EXISTS `prompt_template`;
CREATE TABLE `prompt_template`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `dimension_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `system_prompt` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `user_prompt_template` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `model_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'qwen-plus',
  `temperature` decimal(3, 2) NULL DEFAULT 0.10,
  `max_tokens` int NULL DEFAULT 2000,
  `response_schema` json NULL,
  `enabled` tinyint(1) NULL DEFAULT 1,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_dimension_version`(`dimension_code` ASC, `version` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of prompt_template
-- ----------------------------
INSERT INTO `prompt_template` VALUES (1, 'CODE_STANDARDS', '代码规范评价模板', 'v2', '你是一位资深 Web 前端编程教师，负责评价学生的代码规范性。\n请根据以下标准进行评分（0-100分）：\n1. 命名规范性：变量/函数名是否符合驼峰命名法且语义清晰\n2. 缩进一致性：全文缩进风格是否统一\n3. 注释完整性：关键函数和复杂逻辑是否有注释\n4. 代码格式整洁度：空行使用、对齐、括号风格\n5. HTML 语义化：标签是否语义化（避免 div 滥用）\n\n请严格按照 JSON 格式返回评分结果。', '## 学生代码（可能是完整的 HTML 文件，请重点关注其中的 JavaScript 代码部分）\n```{language}\n{final_code}\n```\n\n请按照评价标准给出评分，并以以下 JSON 格式返回：\n{\n  \"score\": 0-100,\n  \"comment\": \"评分理由和改进建议\"\n}', 'qwen-plus', 0.10, 2000, NULL, 1, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `prompt_template` VALUES (2, 'LOGICAL_COMPLETENESS', '逻辑完整性评价模板', 'v2', '你是一位资深 Web 前端编程教师，负责评价学生的代码逻辑完整性。\n请根据以下标准进行评分（0-100分）：\n1. 需求覆盖度：题目要求的功能点是否全部实现\n2. 边界条件处理：是否处理空值、极端输入、类型异常\n3. 控制流合理性：if/else、循环、switch 结构是否合理\n4. 返回值/输出正确性：关键函数返回值是否与预期一致\n5. 代码可执行性：代码是否能无错运行\n\n请严格按照 JSON 格式返回评分结果。', '## 题目要求\n{problem_description}\n\n## 学生代码（可能是完整的 HTML 文件，请重点分析其中的 JavaScript 逻辑）\n```{language}\n{final_code}\n```\n\n请按照评价标准给出评分，并以以下 JSON 格式返回：\n{\n  \"score\": 0-100,\n  \"comment\": \"评分理由和改进建议\"\n}', 'qwen-plus', 0.10, 2000, NULL, 1, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `prompt_template` VALUES (3, 'DEBUGGING', '调试纠错评价模板', 'v2', '你是一位编程教育专家，负责评价学生的调试纠错能力。\n请根据以下标准进行评分（0-100分）：\n1. 错误发现速度：从引入 Bug 到修复的时间间隔\n2. 错误定位准确性：修改位置是否精准命中错误点\n3. 修复方案合理性：修复方式是否为最优解（非绕过）\n4. 调试手段使用：是否使用 console.log、断点、浏览器调试\n5. 错误类型覆盖：是否经历过语法错误→运行时错误→逻辑错误的递进\n\n请严格按照 JSON 格式返回评分结果。', '## 编码过程摘要\n{behavior_summary}\n\n## 学生代码（可能是完整的 HTML 文件）\n```{language}\n{final_code}\n```\n\n请按照评价标准给出评分，并以以下 JSON 格式返回：\n{\n  \"score\": 0-100,\n  \"comment\": \"评分理由和改进建议\"\n}', 'qwen-plus', 0.10, 2000, NULL, 1, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `prompt_template` VALUES (4, 'CODING_EFFICIENCY', '编写效率评价模板', 'v2', '你是一位编程教育专家，负责评价学生的编码效率。\n请根据以下标准进行评分（0-100分）：\n1. 有效编码时间比：实际编写时间 / 总耗时\n2. 代码产出速率：有效代码行数 / 编码时长\n3. 编码节奏稳定性：是否存在长时间停顿\n4. 代码复用意识：是否提取公共函数/避免重复代码\n5. 自动补全利用率：使用 IDE 智能提示 vs 手动敲入比例\n\n请严格按照 JSON 格式返回评分结果。', '## 编码行为摘要\n{behavior_summary}\n\n## 学生代码（可能是完整的 HTML 文件）\n```{language}\n{final_code}\n```\n\n请按照评价标准给出评分，并以以下 JSON 格式返回：\n{\n  \"score\": 0-100,\n  \"comment\": \"评分理由和改进建议\"\n}', 'qwen-plus', 0.10, 2000, NULL, 1, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `prompt_template` VALUES (5, 'ITERATION_OPTIMIZATION', '迭代优化评价模板', 'v2', '你是一位资深 Web 前端开发专家，负责评价学生的代码迭代优化能力。\n请根据以下标准进行评分（0-100分）：\n1. 重构次数与质量：代码结构改进的次数及改进幅度\n2. 性能优化意识：是否优化循环、减少 DOM 操作、消除冗余\n3. 可读性提升：迭代后代码可读性是否提升\n4. 模块化程度：代码是否从\"一坨\"逐步拆分为模块\n5. 最终代码质量：最终版本相较首版的综合提升幅度\n\n请严格按照 JSON 格式返回评分结果。', '## 学生代码（可能是完整的 HTML 文件）\n```{language}\n{final_code}\n```\n\n请按照评价标准给出评分，并以以下 JSON 格式返回：\n{\n  \"score\": 0-100,\n  \"comment\": \"评分理由和改进建议\"\n}', 'qwen-plus', 0.10, 2000, NULL, 1, '2026-05-06 14:27:11', '2026-05-06 14:27:11');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `real_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'STUDENT',
  `class_id` bigint NULL DEFAULT NULL,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'teacher', '123456', '张老师', 'TEACHER', 1, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `users` VALUES (2, 'student1', '123456', '张三', 'STUDENT', 1, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `users` VALUES (3, 'student2', '123456', '李四', 'STUDENT', 1, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `users` VALUES (4, 'student3', '123456', '王五', 'STUDENT', 1, NULL, '2026-05-06 14:27:11', '2026-05-06 14:27:11');
INSERT INTO `users` VALUES (5, 'xhz', '123456', '123456', 'STUDENT', NULL, NULL, '2026-05-06 06:40:55', '2026-05-06 06:40:55');

SET FOREIGN_KEY_CHECKS = 1;
