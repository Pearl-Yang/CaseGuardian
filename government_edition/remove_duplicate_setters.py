"""
删除Entity类中重复的setter方法
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要检查重复的文件
targets = [
    'QualityIssue.java',
    'PreEvaluationTask.java',
    'CaseTimeLimit.java',
    'LegalDocument.java',
    'User.java',
    'CardCorrectionFeedback.java',
]

for filename in targets:
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    original = content
    # 查找所有 setter 方法
    # 模式: "    public void setXxx(Type var) { ... }"
    setter_pattern = r'    public void set(\w+)\s*\([^)]*\)\s*\{[^}]*\}'
    setters = list(re.finditer(setter_pattern, content))
    # 统计重复的方法名
    seen = {}
    duplicates = []
    for m in setters:
        name = m.group(1)
        if name in seen:
            duplicates.append(m)
            print(f"[DUPLICATE] {filename}: {name}")
        else:
            seen[name] = m

    # 从后往前删除重复的
    if duplicates:
        for m in reversed(duplicates):
            content = content[:m.start()] + content[m.end()+1:]
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)
        print(f"[FIXED] {filename}: 删除了 {len(duplicates)} 个重复setter")
    else:
        print(f"[OK] {filename}: 无重复setter")

print("\n完成")
