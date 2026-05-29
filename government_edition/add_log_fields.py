"""
为使用@Slf4j的类添加log字段
"""
import os
import re

# 需要处理的文件
files_with_slf4j = [
    r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\controller\CardFillController.java",
    r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\service\impl\NlpExtractionServiceImpl.java",
    r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\service\impl\LlmServiceImpl.java",
    r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\service\impl\CardFillServiceImpl.java",
    r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\service\impl\DocumentParseServiceImpl.java",
    r"D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\service\impl\DocumentUploadServiceImpl.java",
]

for filepath in files_with_slf4j:
    if not os.path.exists(filepath):
        print(f"[SKIP] 文件不存在: {os.path.basename(filepath)}")
        continue

    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    # 检查是否已有log字段
    if re.search(r'protected\s+final\s+Logger\s+log\s*=', content):
        print(f"[SKIP] 已有log字段: {os.path.basename(filepath)}")
        continue

    # 在类开始后添加log字段
    # 找第一个字段或方法的位置
    pattern = r'(public\s+class\s+\w+\s*\{)\s*\n'
    m = re.search(pattern, content)
    if not m:
        print(f"[ERR] 找不到类定义: {os.path.basename(filepath)}")
        continue

    # 在类定义后插入log字段
    pos = m.end()
    log_field = "\n    protected final Logger log = LoggerFactory.getLogger(getClass());\n"
    new_content = content[:pos] + log_field + content[pos:]

    # 确保有import org.slf4j.Logger和LoggerFactory
    if 'import org.slf4j.Logger;' not in content:
        new_content = new_content.replace('import lombok.extern.slf4j.Slf4j;\n',
                                          'import lombok.extern.slf4j.Slf4j;\nimport org.slf4j.Logger;\nimport org.slf4j.LoggerFactory;\n')
    elif 'import org.slf4j.LoggerFactory;' not in content:
        new_content = new_content.replace('import org.slf4j.Logger;\n',
                                          'import org.slf4j.Logger;\nimport org.slf4j.LoggerFactory;\n')

    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(new_content)
    print(f"[OK] 添加log字段: {os.path.basename(filepath)}")

print("完成！")
