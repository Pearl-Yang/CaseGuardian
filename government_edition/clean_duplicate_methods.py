"""
清理Entity类中重复的getter/setter方法
删除错误命名的重复方法（isXxx格式的getter和setter）
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要清理的文件
files_to_clean = [
    'QualityRule.java',
    'QualityIssue.java',
    'PreEvaluationTask.java',
    'CaseTimeLimit.java',
    'ValueDictionary.java',
    'AssessmentIndicator.java',
    'DocumentTypeConfig.java',
    'AssessmentDetail.java',
    'TodoItem.java',
    'CaseTimeNode.java',
    'CaseStage.java',
    'CaseCardConfig.java',
]

for filename in files_to_clean:
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    original = content
    changed = False

    # 替换错误模式
    # 匹配 isIsxxx 格式的getter
    pattern1 = r'\n    public Boolean isIs[a-z][a-z]+\(\) \{\n        return this\.\w+;\n    \}\n'
    if re.search(pattern1, content):
        content = re.sub(pattern1, '\n', content)
        print(f"[FIX] {filename}: 删除了错误的isIs getter")
        changed = True

    # 匹配 setIsxxx 格式的setter（xxx全是小写）
    pattern2 = r'\n    public void setIs[a-z][a-z]+\(Boolean \w+\) \{\n        this\.\w+ = \w+;\n    \}\n'
    while re.search(pattern2, content):
        content = re.sub(pattern2, '\n', content, count=1)
        print(f"[FIX] {filename}: 删除了错误的setIs setter")
        changed = True

    # 匹配其他小写格式的getter
    pattern3 = r'\n    public Boolean getIs[a-z][a-z]+\(\) \{\n        return this\.\w+;\n    \}\n'
    while re.search(pattern3, content):
        content = re.sub(pattern3, '\n', content, count=1)
        print(f"[FIX] {filename}: 删除了错误的getIs getter")
        changed = True

    if changed:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)
    else:
        print(f"[OK] {filename}")

print("\n完成！")
