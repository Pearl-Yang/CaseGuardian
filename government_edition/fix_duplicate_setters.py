"""
批量删除Entity类中重复的setter方法
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要检查的文件
target_files = [
    "QualityIssue.java",
    "PreEvaluationTask.java",
    "CaseTimeNode.java",
    "CaseStage.java",
    "CaseSubscription.java",
]

for filename in target_files:
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] 不存在: {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 查找重复的 setter 方法
    # 模式：一个 setter 后面紧跟另一个同名的 setter
    pattern = r'(    public void set\w+\([^)]*\) \{[^}]*\n\})\n\s+public void set\w+\([^)]*\) \{[^}]*\n\}'
    matches = list(re.finditer(pattern, content, re.DOTALL))

    if matches:
        # 删除第二个重复的
        for m in reversed(matches):
            # 提取第二个 setter
            second = m.group(0).split('\n}\n')[1] + '\n}'
            content = content.replace(m.group(0), m.group(0).split('\n}\n')[0] + '\n}\n')
            print(f"[FIX] 删除重复setter: {filename}: {second.strip()[:60]}")
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)
    else:
        print(f"[OK] 无重复: {filename}")

print("\n完成")
