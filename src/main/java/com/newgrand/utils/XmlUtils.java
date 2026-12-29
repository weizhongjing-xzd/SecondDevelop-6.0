package com.newgrand.utils;

import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import javax.xml.parsers.*;
import javax.xml.xpath.*;
import java.io.*;
import java.util.*;
import java.util.stream.*;

/**
 * XML解析工具类
 * 提供DOM和XPath两种解析方式
 */

public class XmlUtils {

    /**
     * 将XML字符串转换为Document对象
     */
    public static Document parseXmlString(String xmlString) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); // 防止XXE攻击
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xmlString)));
    }

    /**
     * 获取节点属性值
     */
    public static String getAttributeValue(Node node, String attrName) {
        if (node == null || !(node instanceof Element)) return null;
        return ((Element) node).getAttribute(attrName);
    }

    /**
     * 获取节点的文本内容
     */
    public static String getNodeText(Node node) {
        if (node == null) return null;
        return node.getTextContent().trim();
    }

    /**
     * 通过XPath表达式获取字符串值
     */
    public static String getStringByXPath(Document doc, String xpathExpr) throws XPathExpressionException {
        XPathFactory xPathfactory = XPathFactory.newInstance();
        XPath xpath = xPathfactory.newXPath();
        return xpath.evaluate(xpathExpr, doc);
    }

    /**
     * 通过XPath表达式获取节点列表
     */
    public static NodeList getNodesByXPath(Document doc, String xpathExpr) throws XPathExpressionException {
        XPathFactory xPathfactory = XPathFactory.newInstance();
        XPath xpath = xPathfactory.newXPath();
        XPathExpression expr = xpath.compile(xpathExpr);
        return (NodeList) expr.evaluate(doc, XPathConstants.NODESET);
    }

    /**
     * 获取指定标签名的所有节点
     */
    public static List<Node> getNodesByTagName(Document doc, String tagName) {
        NodeList nodeList = doc.getElementsByTagName(tagName);
        return nodeListToStream(nodeList).collect(Collectors.toList());
    }

    /**
     * 将NodeList转换为Stream<Node>
     */
    public static Stream<Node> nodeListToStream(NodeList nodeList) {
        return IntStream.range(0, nodeList.getLength()).mapToObj(nodeList::item);
    }

    /**
     * 将XML节点转换为Map
     */
    public static Map<String, String> nodeToMap(Node node) {
        if (node == null) return Collections.emptyMap();

        Map<String, String> map = new HashMap<>();
        NamedNodeMap attributes = node.getAttributes();

        if (attributes != null) {
            for (int i = 0; i < attributes.getLength(); i++) {
                Node attr = attributes.item(i);
                map.put(attr.getNodeName(), attr.getNodeValue());
            }
        }

        map.put("textContent", getNodeText(node));
        return map;
    }

    /**
     * 将XML节点列表转换为List<Map>
     */
    public static List<Map<String, String>> nodesToMapList(NodeList nodeList) {
        return nodeListToStream(nodeList)
                .map(XmlUtils::nodeToMap)
                .collect(Collectors.toList());
    }

    /**
     * 解析示例XML中的DataSet和Row数据
     */
    public static Map<String, List<String[]>> parseDataSet(Document doc) throws XPathExpressionException {
        Map<String, List<String[]>> result = new HashMap<>();

        // 获取Field属性
        String fieldAttr = getStringByXPath(doc, "/DataSet/@Field");
        if (fieldAttr != null && !fieldAttr.isEmpty()) {
            String[] fields = fieldAttr.split("\\|");
            result.put("fields", Collections.singletonList(fields));
        }

        // 获取所有Row数据
        NodeList rows = getNodesByXPath(doc, "//Row");
        List<String[]> rowDataList = nodeListToStream(rows)
                .map(row -> {
                    String data = getAttributeValue(row, "Data");
                    return data != null ? data.split("\\|") : new String[0];
                })
                .collect(Collectors.toList());

        result.put("rows", rowDataList);
        return result;
    }

    /**
     * 将XML字符串解析为Map结构
     */
    public static Map<String, Object> parseXmlToMap(String xmlString) throws Exception {
        Document doc = parseXmlString(xmlString);
        return parseNodeToMap(doc.getDocumentElement());
    }

    /**
     * 递归将XML节点转换为Map
     */
    private static Map<String, Object> parseNodeToMap(Node node) {
        Map<String, Object> map = new LinkedHashMap<>();

        // 处理属性
        NamedNodeMap attributes = node.getAttributes();
        if (attributes != null && attributes.getLength() > 0) {
            Map<String, String> attrMap = new LinkedHashMap<>();
            for (int i = 0; i < attributes.getLength(); i++) {
                Node attr = attributes.item(i);
                attrMap.put(attr.getNodeName(), attr.getNodeValue());
            }
            map.put("attributes", attrMap);
        }

        // 处理子节点
        NodeList childNodes = node.getChildNodes();
        if (childNodes.getLength() > 0) {
            boolean hasElementChildren = false;
            Map<String, Object> childrenMap = new LinkedHashMap<>();

            for (int i = 0; i < childNodes.getLength(); i++) {
                Node child = childNodes.item(i);

                if (child.getNodeType() == Node.ELEMENT_NODE) {
                    hasElementChildren = true;
                    String nodeName = child.getNodeName();

                    // 处理重复节点
                    if (childrenMap.containsKey(nodeName)) {
                        Object existing = childrenMap.get(nodeName);
                        List<Map<String, Object>> list;

                        if (existing instanceof List) {
                            list = (List<Map<String, Object>>) existing;
                        } else {
                            list = new ArrayList<>();
                            list.add((Map<String, Object>) existing);
                            childrenMap.put(nodeName, list);
                        }

                        list.add(parseNodeToMap(child));
                    } else {
                        childrenMap.put(nodeName, parseNodeToMap(child));
                    }
                }
            }

            if (hasElementChildren) {
                map.put("children", childrenMap);
            } else {
                // 只有文本内容
                String textContent = node.getTextContent().trim();
                if (!textContent.isEmpty()) {
                    map.put("value", textContent);
                }
            }
        }

        return map;
    }
}