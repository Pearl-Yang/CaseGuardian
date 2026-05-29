"""
清理Entity类中的重复和错误命名的setter方法
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要清理的文件
targets = {
    'QualityRule.java': ['isactive', 'issystem'],
    'QualityIssue.java': ['isdeleted', 'isautodetected', 'isignored'],
    'PreEvaluationTask.java': ['isdeleted', 'isneedmanualreview'],
    'CaseTimeLimit.java': ['isdefenseoverdue', 'isevidenceoverdue', 'ishearingnoticeoverdue', 'isjudgmentdeliveryoverdue', 'isarchiveoverdue'],
    'ValueDictionary.java': ['isactive'],
    'AssessmentIndicator.java': ['isactive'],
    'DocumentTypeConfig.java': ['isactive'],
    'AssessmentDetail.java': ['isoverdue', 'isarchived', 'isarchiveoverdue'],
    'TodoItem.java': ['isreminded'],
    'CaseTimeNode.java': ['iscompleted', 'iswarning'],
    'CaseStage.java': ['iswarning'],
    'CaseCardConfig.java': ['isrequired'],
}

for filename, wrong_suffixes in targets.items():
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] 不存在: {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    original_content = content
    for suffix in wrong_suffixes:
        # 匹配错误的setter方法: 例如 setisdefenseoverdue(Boolean ...) { ... }
        pattern = rf'    public void set{suffix}\([^)]*\)\s*\{{[^}}*\}}'
        matches = list(re.finditer(pattern, content))
        if matches:
            # 从后往前删除，避免索引变化
            for m in reversed(matches):
                content = content[:m.start()] + content[m.end()+1:]
            print(f"[FIX] {filename}: 删除了 {len(matches)} 个错误的 set{suffix} 方法")

    if content != original_content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

print("\n完成")
