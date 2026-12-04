package com.ruoyi.ai.llm;

import java.util.List;
import java.util.Map;

/**
 * Mock 模式示例内容：未配置 API Key 时返回，供全链路演示使用。
 * 内容均为静态示例，与真实模型输出格式一致（JSON 结构与契约相同）。
 *
 * @author ruoyi-ai
 */
public class MockContent
{
    public static String of(String kind, List<Map<String, String>> messages)
    {
        if (kind == null)
        {
            kind = "";
        }
        switch (kind)
        {
            case "profile":
                return "{\"basic\":{\"grade\":\"大二\",\"major\":\"计算机科学与技术\",\"course\":\"数据结构\"},"
                        + "\"level\":{\"subject\":\"数据结构\",\"selfRated\":2},"
                        + "\"goal\":\"通过期末考试，掌握树与图\","
                        + "\"style\":[\"图文\",\"刷题\"],\"timePerDay\":30,"
                        + "\"weakPoints\":[\"红黑树\",\"B树\"],\"interests\":[\"人工智能\"],"
                        + "\"behavior\":{\"accuracy\":0,\"completion\":0,\"totalMinutes\":0}}";
            case "planner":
                return "[{\"title\":\"先补基础：二叉树遍历\",\"pointName\":\"二叉树遍历\",\"orderNum\":1,\"suggestType\":\"DOC\"},"
                        + "{\"title\":\"攻克薄弱点：红黑树\",\"pointName\":\"红黑树\",\"orderNum\":2,\"suggestType\":\"MINDMAP\"},"
                        + "{\"title\":\"刷题巩固：红黑树\",\"pointName\":\"红黑树\",\"orderNum\":3,\"suggestType\":\"QUIZ\"}]";
            case "doc":
                return "# 二叉树遍历\n\n## 学习目标\n\n- 理解前序、中序、后序遍历的定义\n- 能手写递归与非递归实现\n\n## 前置知识\n\n递归、栈的基本操作。\n\n## 概念讲解\n\n前序遍历：根 → 左 → 右；中序遍历：左 → 根 → 右；后序遍历：左 → 右 → 根。\n\n## 示例\n\n对根为 A、左孩子 B、右孩子 C 的二叉树，前序结果为 A B C，中序结果为 B A C。\n\n## 小结\n\n三种遍历只有访问根的时机不同，递归实现最直观，非递归实现借助栈完成。\n\n> 本内容由 Mock 模式生成，配置 API Key 后将由真实模型生成。";
            case "mindmap":
                return "{\"root\":{\"label\":\"红黑树\",\"children\":["
                        + "{\"label\":\"定义\",\"children\":[{\"label\":\"自平衡二叉搜索树\"},{\"label\":\"五个性质\"}]},"
                        + "{\"label\":\"操作\",\"children\":[{\"label\":\"插入\"},{\"label\":\"删除\"},{\"label\":\"旋转\"}]},"
                        + "{\"label\":\"应用\",\"children\":[{\"label\":\"Java TreeMap\"},{\"label\":\"Linux CFS 调度\"}]}]}}";
            case "quiz":
                return "{\"questions\":["
                        + "{\"type\":\"choice\",\"stem\":\"红黑树的每个节点颜色是？\",\"options\":[\"A.红色或黑色\",\"B.红色或白色\",\"C.黑色或白色\",\"D.红色或绿色\"],\"answer\":\"A\",\"analysis\":\"红黑树节点只有红、黑两种颜色。\",\"difficulty\":1},"
                        + "{\"type\":\"choice\",\"stem\":\"红黑树从根到叶子的最长路径不超过最短路径的几倍？\",\"options\":[\"A.1倍\",\"B.2倍\",\"C.3倍\",\"D.4倍\"],\"answer\":\"B\",\"analysis\":\"由红黑树性质可推得最长路径不超过最短路径的 2 倍。\",\"difficulty\":2},"
                        + "{\"type\":\"choice\",\"stem\":\"红黑树插入新节点时，新节点初始颜色通常是？\",\"options\":[\"A.黑色\",\"B.红色\",\"C.随机\",\"D.取决于父节点\"],\"answer\":\"B\",\"analysis\":\"新节点染红可减少对黑色高度的破坏，再通过调整恢复性质。\",\"difficulty\":2},"
                        + "{\"type\":\"fill\",\"stem\":\"红黑树的根节点一定是____色。\",\"options\":[],\"answer\":\"黑\",\"analysis\":\"性质之一：根节点是黑色。\",\"difficulty\":1},"
                        + "{\"type\":\"qa\",\"stem\":\"简述红黑树插入后需要做哪些调整、为什么。\",\"options\":[],\"answer\":\"要点：变色与旋转；恢复红黑性质，保持黑色高度一致与无连续红节点。\",\"analysis\":\"插入可能破坏性质 4（红节点的孩子为黑），通过叔叔节点颜色分情况变色或旋转修复。\",\"difficulty\":3}]}";
            case "reading":
                return "{\"items\":["
                        + "{\"title\":\"《数据结构》（严蔚敏）第 7 章：查找\",\"source\":\"教材章节\",\"level\":\"基础\",\"minutes\":20,\"summary\":\"系统讲红黑树的定义与性质，适合先建立完整概念。\"},"
                        + "{\"title\":\"红黑树可视化演示\",\"source\":\"在线交互工具\",\"level\":\"基础\",\"minutes\":10,\"summary\":\"动手操作插入与删除，直观看到旋转与变色过程。\"},"
                        + "{\"title\":\"Linux 内核红黑树应用分析\",\"source\":\"技术博客\",\"level\":\"进阶\",\"minutes\":15,\"summary\":\"了解红黑树在真实工程中的使用方式。\"}]}";
            case "script":
                return "{\"title\":\"3 分钟看懂红黑树\",\"scenes\":["
                        + "{\"index\":1,\"duration\":\"30s\",\"visual\":\"画面：一棵普通二叉搜索树退化成链表示意图，字幕：为什么需要平衡？\",\"narration\":\"大家好，今天我们用 3 分钟看懂红黑树。先看这棵树，它退化成了一条链，查找和链表一样慢。\"},"
                        + "{\"index\":2,\"duration\":\"30s\",\"visual\":\"画面：节点逐个染上红黑两色，字幕：红黑树登场\",\"narration\":\"红黑树给每个节点染上红或黑两种颜色，并约定五条性质，换取近似平衡。\"},"
                        + "{\"index\":3,\"duration\":\"30s\",\"visual\":\"画面：插入新节点后变色与左旋动画\",\"narration\":\"插入新节点先染红，如果违反规则，就通过变色和旋转修复。\"},"
                        + "{\"index\":4,\"duration\":\"30s\",\"visual\":\"画面：最长路径与最短路径对比动画\",\"narration\":\"修复后，最长路径不会超过最短路径的两倍，查找始终保持对数级。\"},"
                        + "{\"index\":5,\"duration\":\"30s\",\"visual\":\"画面：TreeMap 与内核调度器图标\",\"narration\":\"Java 的 TreeMap、Linux 调度器都在用它。下一节我们动手实现一棵红黑树。\"}]}";
            case "code":
                return "{\"language\":\"java\",\"code\":\"// 中序遍历（递归）\\npublic void inorder(TreeNode root) {\\n    if (root == null) {\\n        return;\\n    }\\n    inorder(root.left);\\n    System.out.print(root.val + \\\" \\\");\\n    inorder(root.right);\\n}\","
                        + "\"explanation\":\"递归实现中序遍历：先遍历左子树，再访问根节点，最后遍历右子树。对二叉搜索树，中序遍历结果为升序序列。\","
                        + "\"steps\":[\"新建 TreeNode 类，含 val、left、right\",\"按示例构造一棵二叉树\",\"调用 inorder 方法并观察输出\"],"
                        + "\"expectedOutput\":\"按升序输出全部节点值，例如：1 2 3 4 5\"}";
            case "reviewer":
                return "{\"passed\":true,\"issues\":[]}";
            case "tutor":
                return "红黑树是一种**自平衡二叉搜索树**，它用 5 条性质换取近似平衡：\n\n1. 每个节点是红色或黑色；\n2. 根节点是黑色；\n3. 叶子节点（NIL）是黑色；\n4. 红色节点的两个孩子都是黑色；\n5. 从任一节点到其叶子节点的所有路径，黑色节点数相同。\n\n正因为性质 5，查找、插入、删除的时间复杂度都是 **O(log n)**。\n\n> 本回答由 Mock 模式生成，配置 API Key 后将由真实模型回答。";
            default:
                return "Mock 模式示例回答：已收到你的请求。配置 SILICONFLOW_API_KEY 后，这里将返回真实模型生成的内容。";
        }
    }
}
