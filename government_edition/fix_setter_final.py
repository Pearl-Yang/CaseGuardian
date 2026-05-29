"""
批量修复Entity类setter命名：将setIsXxx形式改为正确的驼峰命名
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要修复的文件和错误的setter模式
fix_patterns = {
    'CaseTimeLimit.java': [
        ('setIsdefenseoverdue', 'setIsDefenseOverdue'),
        ('setIsevidenceoverdue', 'setIsEvidenceOverdue'),
        ('setIshearingnoticeoverdue', 'setIsHearingNoticeOverdue'),
        ('setIsjudgmentdeliveryoverdue', 'setIsJudgmentDeliveryOverdue'),
        ('setIsarchiveoverdue', 'setIsArchiveOverdue'),
    ],
    'QualityRule.java': [
        ('setIsactive', 'setIsActive'),
        ('setIssystem', 'setIsSystem'),
    ],
    'QualityIssue.java': [
        ('setIsautodetected', 'setIsAutoDetected'),
        ('setIsignored', 'setIsIgnored'),
    ],
    'PreEvaluationTask.java': [
        ('setIsneedmanualreview', 'setIsNeedManualReview'),
    ],
    'ValueDictionary.java': [
        ('setIsactive', 'setIsActive'),
    ],
    'AssessmentIndicator.java': [
        ('setIsactive', 'setIsActive'),
    ],
    'DocumentTypeConfig.java': [
        ('setIsactive', 'setIsActive'),
    ],
    'AssessmentDetail.java': [
        ('setIsoverdue', 'setIsOverdue'),
        ('setIsarchived', 'setIsArchived'),
        ('setIsarchiveoverdue', 'setIsArchiveOverdue'),
    ],
    'TodoItem.java': [
        ('setIsreminded', 'setIsReminded'),
    ],
    'CaseTimeNode.java': [
        ('setIscompleted', 'setIsCompleted'),
        ('setIswarning', 'setIsWarning'),
    ],
    'CaseStage.java': [
        ('setIswarning', 'setIsWarning'),
    ],
    'CaseCardConfig.java': [
        ('setIsrequired', 'setIsRequired'),
    ],
}

for filename, patterns in fix_patterns.items():
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] {filename} 不存在")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    fixed = False
    for wrong, correct in patterns:
        if wrong in content:
            content = content.replace(wrong, correct)
            print(f"[FIX] {filename}: {wrong} -> {correct}")
            fixed = True

    if fixed:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

print("\n完成！")
