package com.legal.university.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI智能填写服务
 * 根据案件文档内容，智能识别和提取财物信息
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmartFillService {

    // 财物类型关键词
    private static final Map<String, String[]> PROPERTY_CATEGORIES = new HashMap<>();
    
    static {
        // 电子设备
        PROPERTY_CATEGORIES.put("手机", new String[]{"手机", "iPhone", "华为", "小米", "OPPO", "vivo", "三星"});
        PROPERTY_CATEGORIES.put("电脑", new String[]{"电脑", "笔记本", "台式机", "MAC", "ThinkPad"});
        PROPERTY_CATEGORIES.put("车辆", new String[]{"汽车", "车辆", "摩托车", "电动车", "轿车", "SUV"});
        PROPERTY_CATEGORIES.put("银行卡", new String[]{"银行卡", "信用卡", "储蓄卡"});
        
        // 贵重物品
        PROPERTY_CATEGORIES.put("珠宝首饰", new String[]{"戒指", "项链", "手镯", "耳环", "珠宝", "首饰"});
        PROPERTY_CATEGORIES.put("名表", new String[]{"手表", "劳力士", "欧米茄", "浪琴"});
        PROPERTY_CATEGORIES.put("字画", new String[]{"字画", "书画", "书法", "油画"});
        PROPERTY_CATEGORIES.put("古董", new String[]{"古董", "文物", "玉器", "瓷器"});
        
        // 文件证照
        PROPERTY_CATEGORIES.put("证件", new String[]{"身份证", "驾驶证", "护照", "户口本", "房产证"});
        PROPERTY_CATEGORIES.put("合同", new String[]{"合同", "协议", "契约"});
        
        // 现金/资金
        PROPERTY_CATEGORIES.put("现金", new String[]{"现金", "人民币", "美元", "欧元"});
        PROPERTY_CATEGORIES.put("存款", new String[]{"存款", "账户", "银行"});
    }

    /**
     * 智能识别财物信息
     * @param document 案件文档内容
     * @param caseType 案件类型（民事/刑事/行政）
     * @return 识别出的财物信息列表
     */
    public List<Map<String, Object>> smartRecognize(String document, String caseType) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 识别手机IMEI/SN
        recognizeIMEI(document, result);
        
        // 识别车辆信息（车架号VIN）
        recognizeVehicle(document, result);
        
        // 识别银行卡/账号
        recognizeBankCard(document, result);
        
        // 识别身份证号
        recognizeIDCard(document, result);
        
        // 识别金额
        recognizeAmount(document, result);
        
        // 识别贵重物品
        recognizeValuables(document, result);
        
        // 识别合同/证件
        recognizeDocuments(document, result);
        
        // 分配序号
        for (int i = 0; i < result.size(); i++) {
            result.get(i).put("itemNo", i + 1);
            result.get(i).put("acquireMethod", "查封"); // 默认查封
        }
        
        return result;
    }

    /**
     * 识别IMEI/SN码（手机、电子产品序列号）
     */
    private void recognizeIMEI(String doc, List<Map<String, Object>> result) {
        // IMEI格式：15位数字
        Pattern imeiPattern = Pattern.compile("\\b\\d{15}\\b");
        Matcher imeiMatcher = imeiPattern.matcher(doc);
        
        while (imeiMatcher.find()) {
            String imei = imeiMatcher.group();
            // 提取IMEI前后的上下文
            String context = getContext(doc, imeiMatcher.start(), 50);
            
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "手机");
            item.put("identifier", imei);
            item.put("specification", extractModel(doc, imeiMatcher.start()));
            item.put("quantity", "1");
            item.put("unit", "部");
            item.put("owner", extractOwner(doc, imeiMatcher.start()));
            item.put("statusRemark", context);
            result.add(item);
        }
        
        // SN码格式：字母数字组合
        Pattern snPattern = Pattern.compile("(?:SN|序列号|设备号)[：: ]*([A-Z0-9]{8,20})", Pattern.CASE_INSENSITIVE);
        Matcher snMatcher = snPattern.matcher(doc);
        while (snMatcher.find()) {
            String sn = snMatcher.group(1);
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "电子设备");
            item.put("identifier", sn);
            item.put("specification", "见备注");
            item.put("quantity", "1");
            item.put("unit", "台");
            item.put("owner", extractOwner(doc, snMatcher.start()));
            item.put("statusRemark", "序列号：" + sn);
            result.add(item);
        }
    }

    /**
     * 识别车辆（VIN码/车架号）
     */
    private void recognizeVehicle(String doc, List<Map<String, Object>> result) {
        // VIN码：17位字符
        Pattern vinPattern = Pattern.compile("\\b[A-Z0-9]{17}\\b");
        Matcher vinMatcher = vinPattern.matcher(doc);
        
        while (vinMatcher.find()) {
            String vin = vinMatcher.group();
            String context = getContext(doc, vinMatcher.start(), 50);
            
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "车辆");
            item.put("identifier", vin);
            item.put("specification", extractVehicleModel(doc, vinMatcher.start()));
            item.put("quantity", "1");
            item.put("unit", "辆");
            item.put("owner", extractOwner(doc, vinMatcher.start()));
            item.put("statusRemark", "车架号：" + vin + "；" + context);
            result.add(item);
        }
        
        // 车牌号识别
        Pattern platePattern = Pattern.compile("[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼使领][A-Z][A-Z0-9]{5,6}");
        Matcher plateMatcher = platePattern.matcher(doc);
        while (plateMatcher.find()) {
            String plate = plateMatcher.group();
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "车辆");
            item.put("identifier", plate);
            item.put("specification", extractVehicleModel(doc, plateMatcher.start()));
            item.put("quantity", "1");
            item.put("unit", "辆");
            item.put("owner", extractOwner(doc, plateMatcher.start()));
            item.put("statusRemark", "车牌号：" + plate);
            result.add(item);
        }
    }

    /**
     * 识别银行卡/账号
     */
    private void recognizeBankCard(String doc, List<Map<String, Object>> result) {
        // 银行卡号：16-19位数字
        Pattern cardPattern = Pattern.compile("\\b(\\d{16,19})\\b");
        Matcher cardMatcher = cardPattern.matcher(doc);
        
        while (cardMatcher.find()) {
            String cardNum = cardMatcher.group();
            String context = getContext(doc, cardMatcher.start(), 50);
            
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "银行卡");
            item.put("identifier", maskCardNumber(cardNum));
            item.put("specification", "银行卡");
            item.put("quantity", "1");
            item.put("unit", "张");
            item.put("owner", extractOwner(doc, cardMatcher.start()));
            item.put("statusRemark", context);
            result.add(item);
        }
        
        // 银行账号（带银行名称）
        Pattern accountPattern = Pattern.compile("(?:中国银行|工商银行|建设银行|农业银行|招商银行|交通银行)[^\\d]{0,10}(\\d{16,19})");
        Matcher accountMatcher = accountPattern.matcher(doc);
        while (accountMatcher.find()) {
            String account = accountMatcher.group(1);
            String bank = extractBankName(doc, accountMatcher.start());
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", bank + "账户");
            item.put("identifier", maskCardNumber(account));
            item.put("specification", "银行账户");
            item.put("quantity", "1");
            item.put("unit", "个");
            item.put("owner", extractOwner(doc, accountMatcher.start()));
            item.put("statusRemark", bank + "账号");
            result.add(item);
        }
    }

    /**
     * 识别身份证号
     */
    private void recognizeIDCard(String doc, List<Map<String, Object>> result) {
        Pattern idPattern = Pattern.compile("\\b[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]\\b");
        Matcher idMatcher = idPattern.matcher(doc);
        
        while (idMatcher.find()) {
            String idNum = idMatcher.group();
            String context = getContext(doc, idMatcher.start(), 50);
            
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "身份证");
            item.put("identifier", maskIDNumber(idNum));
            item.put("specification", "中华人民共和国居民身份证");
            item.put("quantity", "1");
            item.put("unit", "张");
            item.put("owner", extractOwner(doc, idMatcher.start()));
            item.put("statusRemark", context);
            result.add(item);
        }
    }

    /**
     * 识别金额
     */
    private void recognizeAmount(String doc, List<Map<String, Object>> result) {
        // 识别人民币金额
        Pattern amountPattern = Pattern.compile("(?:人民币|￥|¥|RMB)?\\s*([\\d,]+\\.?\\d*)\\s*(?:万元|千元|元|角|分)");
        Matcher amountMatcher = amountPattern.matcher(doc);
        
        while (amountMatcher.find()) {
            String amountStr = amountMatcher.group(1).replace(",", "");
            String unit = extractAmountUnit(doc, amountMatcher.start());
            double amount = Double.parseDouble(amountStr);
            
            // 统一转换为元
            if (unit.contains("万")) {
                amount *= 10000;
            } else if (unit.contains("千")) {
                amount *= 1000;
            }
            
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "现金");
            item.put("identifier", "CASH-" + System.currentTimeMillis() + "-" + result.size());
            item.put("specification", "人民币");
            item.put("quantity", String.valueOf(amount));
            item.put("unit", "元");
            item.put("owner", extractOwner(doc, amountMatcher.start()));
            item.put("statusRemark", "涉案现金，原币种：人民币");
            result.add(item);
        }
    }

    /**
     * 识别贵重物品
     */
    private void recognizeValuables(String doc, List<Map<String, Object>> result) {
        for (Map.Entry<String, String[]> entry : PROPERTY_CATEGORIES.entrySet()) {
            String category = entry.getKey();
            String[] keywords = entry.getValue();
            
            for (String keyword : keywords) {
                Pattern pattern = Pattern.compile(keyword + "[\\s\\S]{0,30}(?:价值|估价|鉴定|市值)[\\s\\S]{0,30}(\\d+(?:[.,]\\d+)?)\\s*(?:万元|千元|元)", Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(doc);
                
                while (matcher.find()) {
                    String valueStr = matcher.group(1).replace(",", "").replace(".", "");
                    double value = Double.parseDouble(valueStr);
                    if (matcher.group().contains("万")) {
                        value *= 10000;
                    }
                    
                    Map<String, Object> item = new HashMap<>();
                    item.put("propertyName", category);
                    item.put("identifier", generateIdentifier(category));
                    item.put("specification", keyword);
                    item.put("quantity", "1");
                    item.put("unit", "件");
                    item.put("owner", extractOwner(doc, matcher.start()));
                    item.put("statusRemark", "评估价值：" + value + "元");
                    result.add(item);
                }
            }
        }
    }

    /**
     * 识别文件证照
     */
    private void recognizeDocuments(String doc, List<Map<String, Object>> result) {
        // 房产证
        Pattern housePattern = Pattern.compile("(?:房产证|不动产权证)[编号：]*([A-Z0-9]+)");
        Matcher houseMatcher = housePattern.matcher(doc);
        while (houseMatcher.find()) {
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "不动产权证书");
            item.put("identifier", houseMatcher.group(1));
            item.put("specification", "房屋所有权");
            item.put("quantity", "1");
            item.put("unit", "本");
            item.put("owner", extractOwner(doc, houseMatcher.start()));
            item.put("statusRemark", "权证号：" + houseMatcher.group(1));
            result.add(item);
        }
        
        // 合同
        Pattern contractPattern = Pattern.compile("(?:合同|协议)[编号：]*([A-Z0-9-]+)");
        Matcher contractMatcher = contractPattern.matcher(doc);
        while (contractMatcher.find()) {
            Map<String, Object> item = new HashMap<>();
            item.put("propertyName", "合同/协议");
            item.put("identifier", contractMatcher.group(1));
            item.put("specification", "纸质文件");
            item.put("quantity", "1");
            item.put("unit", "份");
            item.put("owner", extractOwner(doc, contractMatcher.start()));
            item.put("statusRemark", "合同编号：" + contractMatcher.group(1));
            result.add(item);
        }
    }

    /**
     * 从文档中提取型号信息
     */
    private String extractModel(String doc, int position) {
        String context = getContext(doc, position, 100);
        Pattern modelPattern = Pattern.compile("(?:型号|Model)[：:]?\\s*([A-Za-z0-9\\-]+)");
        Matcher m = modelPattern.matcher(context);
        if (m.find()) {
            return m.group(1);
        }
        return "详见备注";
    }

    /**
     * 从文档中提取车辆型号
     */
    private String extractVehicleModel(String doc, int position) {
        String context = getContext(doc, position, 100);
        Pattern modelPattern = Pattern.compile("(?:车辆型号|品牌型号)[：:]?\\s*([^\\s,，。]{3,20})");
        Matcher m = modelPattern.matcher(context);
        if (m.find()) {
            return m.group(1);
        }
        return "详见备注";
    }

    /**
     * 从文档中提取所有人/权属人
     */
    private String extractOwner(String doc, int position) {
        // 向前查找最近的姓名
        String beforeContext = doc.substring(Math.max(0, position - 200), position);
        Pattern ownerPattern = Pattern.compile("(?:所有人|权属人|户主|持有人)[：: ]*([^\\s,，。]{2,5})");
        Matcher m = ownerPattern.matcher(beforeContext);
        if (m.find()) {
            return m.group(1);
        }
        return "详见备注";
    }

    /**
     * 从文档中提取银行名称
     */
    private String extractBankName(String doc, int position) {
        String context = getContext(doc, position, 50);
        String[] banks = {"中国银行", "工商银行", "建设银行", "农业银行", "招商银行", "交通银行", "民生银行", "中信银行"};
        for (String bank : banks) {
            if (context.contains(bank)) {
                return bank;
            }
        }
        return "银行";
    }

    /**
     * 提取金额单位
     */
    private String extractAmountUnit(String doc, int position) {
        String context = getContext(doc, position, 30);
        if (context.contains("万")) return "万元";
        if (context.contains("千")) return "千元";
        return "元";
    }

    /**
     * 获取上下文
     */
    private String getContext(String doc, int position, int length) {
        int start = Math.max(0, position - length);
        int end = Math.min(doc.length(), position + length);
        return doc.substring(start, end);
    }

    /**
     * 生成唯一标识码
     */
    private String generateIdentifier(String category) {
        String prefix = category.substring(0, Math.min(2, category.length())).toUpperCase();
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(10);
        String random = String.valueOf(new Random().nextInt(1000));
        return prefix + "-" + timestamp + "-" + random;
    }

    /**
     * 脱敏银行卡号（保留前6后4）
     */
    private String maskCardNumber(String cardNum) {
        if (cardNum.length() <= 10) return cardNum;
        return cardNum.substring(0, 6) + "****" + cardNum.substring(cardNum.length() - 4);
    }

    /**
     * 脱敏身份证号（保留前6后4）
     */
    private String maskIDNumber(String idNum) {
        if (idNum.length() < 10) return idNum;
        return idNum.substring(0, 6) + "********" + idNum.substring(idNum.length() - 4);
    }

    /**
     * 根据财物名称智能推断取得方式
     */
    public String inferAcquireMethod(String propertyName, String caseType) {
        if (caseType != null && caseType.contains("刑")) {
            if (propertyName.contains("现金") || propertyName.contains("银行卡")) {
                return "追缴";
            }
            return "扣押";
        }
        return "查封";
    }

    /**
     * 根据清单类型获取对应的表格模板
     */
    public Map<String, Object> getTemplateInfo(Integer type) {
        Map<String, Object> template = new HashMap<>();
        
        if (type == null) {
            type = 1;
        }
        
        switch (type) {
            case 1:
                template.put("title", "查封(扣押、冻结)财产清单");
                template.put("columns", new String[]{
                    "编号", "财物名称", "规格型号/特征", "数量/数额", "单位",
                    "权属人", "取得方式", "唯一识别码", "备注"
                });
                template.put("requiredFields", new String[]{
                    "propertyName", "quantity", "owner", "identifier"
                });
                break;
                
            case 2:
                template.put("title", "证照(财物)保管清单");
                template.put("columns", new String[]{
                    "编号", "证照/财物名称", "证件号码/唯一识别码", "数量/数额", "单位",
                    "保管状态", "取得时间", "备注"
                });
                template.put("requiredFields", new String[]{
                    "propertyName", "identifier", "keepStatus"
                });
                break;
                
            case 3:
                template.put("title", "刑事涉案财物处置清单");
                template.put("columns", new String[]{
                    "编号", "财物名称", "规格/特征", "数量/数额", "单位",
                    "权属性质", "处置状态", "处置依据", "处置结果", "备注"
                });
                template.put("requiredFields", new String[]{
                    "propertyName", "quantity", "ownershipNature", "disposalStatus"
                });
                break;
        }
        
        return template;
    }

    /**
     * 验证清单数据完整性
     */
    public Map<String, Object> validateInventory(List<Map<String, Object>> items, Integer type) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        if (items == null || items.isEmpty()) {
            errors.add("清单明细不能为空");
            result.put("valid", false);
            result.put("errors", errors);
            return result;
        }
        
        for (int i = 0; i < items.size(); i++) {
            Map<String, Object> item = items.get(i);
            String itemName = (String) item.get("propertyName");
            
            if (itemName == null || itemName.trim().isEmpty()) {
                errors.add("第" + (i + 1) + "行：财物名称不能为空");
            }
            
            String identifier = (String) item.get("identifier");
            if (identifier == null || identifier.trim().isEmpty()) {
                warnings.add("第" + (i + 1) + "行：缺少唯一识别码，建议补充SN/IMEI/证号等信息");
            }
            
            String owner = (String) item.get("owner");
            if (owner == null || owner.trim().isEmpty()) {
                warnings.add("第" + (i + 1) + "行：缺少权属人信息");
            }
        }
        
        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        result.put("warnings", warnings);
        result.put("message", errors.isEmpty() ? "验证通过" : "存在错误，请修正");
        
        return result;
    }
}
