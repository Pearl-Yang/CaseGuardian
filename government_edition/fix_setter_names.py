"""
修复Entity类中setter方法的命名错误
例如: setIsdefenseoverdue -> setIsDefenseOverdue
"""
import os
import re

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 需要修复的文件和字段映射
fix_map = {
    'CaseTimeLimit.java': [
        ('isDefenseOverdue', 'is_defense_overdue'),
        ('isEvidenceOverdue', 'is_evidence_overdue'),
        ('isHearingNoticeOverdue', 'is_hearing_notice_overdue'),
        ('isJudgmentDeliveryOverdue', 'is_judgment_delivery_overdue'),
        ('isArchiveOverdue', 'is_archive_overdue'),
    ],
    'QualityRule.java': [
        ('isActive', 'is_active'),
        ('isSystem', 'is_system'),
    ],
    'QualityIssue.java': [
        ('isDeleted', 'deleted'),  # 注意：可能既有isDeleted也有setDeleted
        ('isAutoDetected', 'is_auto_detected'),
        ('isIgnored', 'is_ignored'),
    ],
    'PreEvaluationTask.java': [
        ('isDeleted', 'deleted'),
        ('isNeedManualReview', 'is_need_manual_review'),
    ],
    'ValueDictionary.java': [
        ('isActive', 'is_active'),
    ],
    'AssessmentIndicator.java': [
        ('isActive', 'is_active'),
    ],
    'DocumentTypeConfig.java': [
        ('isActive', 'is_active'),
    ],
    'AssessmentDetail.java': [
        ('isOverdue', 'is_overdue'),
    ],
}

for filename, fields in fix_map.items():
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] 不存在: {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    fixed = False
    for proper_name, field_name in fields:
        # 查找错误的 setter 方法名
        # 错误格式: setIsdefenseoverdue, setIsextendedproperty
        # 我们需要基于field_name生成错误的setter名
        # field_name 如 is_defense_overdue -> 错误setter: setIsdefenseoverdue
        parts = field_name.split('_')
        # 去掉前导的 'is' 如果存在
        if parts[0] == 'is':
            parts = parts[1:]
        # 错误的方式：全部小写连接
        wrong_suffix = ''.join(part.lower() for part in parts)
        wrong_setter = f"set{proper_name[:2].lower() + wrong_suffix}"

        # 正确的 setter
        proper_setter = f"set{proper_name}"

        if wrong_setter in content and proper_setter not in content:
            content = content.replace(wrong_setter, proper_setter)
            print(f"[FIX] {filename}: {wrong_setter} -> {proper_setter}")
            fixed = True
        elif proper_setter in content:
            print(f"[OK] {filename}: {proper_setter} 已存在")
        else:
            # 可能没有这个setter，需要添加
            print(f"[WARN] {filename}: 未找到 {wrong_setter} 或 {proper_setter}")

    if fixed:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(content)

print("\n完成！")
