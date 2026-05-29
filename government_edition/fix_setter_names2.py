"""
修复Entity类中错误的setter命名
映射关系：
- setisdefenseoverdue -> setIsDefenseOverdue
- setisevidenceoverdue -> setIsEvidenceOverdue
- setishearingnoticeoverdue -> setIsHearingNoticeOverdue
- setisjudgmentdeliveryoverdue -> setIsJudgmentDeliveryOverdue
- setisarchiveoverdue -> setIsArchiveOverdue
- setisactive -> setIsActive
- setissystem -> setIsSystem
- setisautodetected -> setIsAutoDetected
- setisignored -> setIsIgnored
- setisneedmanualreview -> setIsNeedManualReview
- setisoverdue -> setIsOverdue
- setisarchived -> setIsArchived
- setisarchiveoverdue -> setIsArchiveOverdue
- setisreminded -> setIsReminded
- setiscompleted -> setIsCompleted
- setiswarning -> setIsWarning
- setisrequired -> setIsRequired
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 错误到正确的映射
fixes = {
    'setisdefenseoverdue': 'setIsDefenseOverdue',
    'setisevidenceoverdue': 'setIsEvidenceOverdue',
    'setishearingnoticeoverdue': 'setIsHearingNoticeOverdue',
    'setisjudgmentdeliveryoverdue': 'setIsJudgmentDeliveryOverdue',
    'setisarchiveoverdue': 'setIsArchiveOverdue',
    'setisactive': 'setIsActive',
    'setissystem': 'setIsSystem',
    'setisautodetected': 'setIsAutoDetected',
    'setisignored': 'setIsIgnored',
    'setisneedmanualreview': 'setIsNeedManualReview',
    'setisoverdue': 'setIsOverdue',
    'setisarchived': 'setIsArchived',
    'setisreminded': 'setIsReminded',
    'setiscompleted': 'setIsCompleted',
    'setiswarning': 'setIsWarning',
    'setisrequired': 'setIsRequired',
}

target_files = [
    'CaseTimeLimit.java',
    'QualityRule.java',
    'QualityIssue.java',
    'PreEvaluationTask.java',
    'ValueDictionary.java',
    'AssessmentIndicator.java',
    'DocumentTypeConfig.java',
    'AssessmentDetail.java',
    'TodoItem.java',
    'CaseTimeNode.java',
    'CaseStage.java',
    'CaseCardConfig.java',
]

for filename in target_files:
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] 不存在: {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    fixed = False
    for wrong, correct in fixes.items():
        if wrong in content and correct not in content:
            content = content.replace(wrong, correct)
            print(f"[FIX] {filename}: {wrong} -> {correct}")
            fixed = True
        elif correct in content:
            pass  # 已经正确

    if fixed:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

print("\n完成！")
