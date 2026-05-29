"""
清理Entity类中的错误setter
"""
import os

entity_dir = r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

# 错误setter的关键词（不区分大小写）
wrong_setters = [
    'setisdefenseoverdue',
    'setisevidenceoverdue',
    'setishearingnoticeoverdue',
    'setisjudgmentdeliveryoverdue',
    'setisarchiveoverdue',
    'setisactive',
    'setissystem',
    'setisautodetected',
    'setisignored',
    'setisneedmanualreview',
    'setisoverdue',
    'setisarchived',
    'setisreminded',
    'setiscompleted',
    'setiswarning',
    'setisrequired',
    'setisdeleted',
]

target_files = [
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

for filename in target_files:
    filepath = os.path.join(entity_dir, filename)
    if not os.path.exists(filepath):
        print(f"[SKIP] {filename}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    new_lines = []
    removed = 0
    skip_next = 0
    for i, line in enumerate(lines):
        if skip_next > 0:
            skip_next -= 1
            removed += 1
            continue
        # 检查是否包含错误setter
        is_wrong = False
        for wrong in wrong_setters:
            if wrong.lower() in line.lower() and 'public void' in line and 'set' in line:
                # 这是一个错误的setter，删除这一行和下一行（方法体）
                # 查找闭合的 }
                j = i + 1
                while j < len(lines):
                    if '}' in lines[j]:
                        skip_next = j - i
                        break
                    j += 1
                is_wrong = True
                break
        if is_wrong:
            removed += 1
            continue
        new_lines.append(line)

    if removed > 0:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.writelines(new_lines)
        print(f"[FIX] {filename}: 删除了 {removed} 行错误setter")
    else:
        print(f"[OK] {filename} 无需清理")

print("\n完成")
