package com.aliang.checkLinks;

import com.aliang.checkLinks.entity.YYY;
import com.aliang.checkLinks.entity.YYYPost;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.commons.lang3.StringUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.swing.*;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class CheckLinks {

    private static Gson gson = new GsonBuilder().disableHtmlEscaping()  // 禁用 HTML 转义
            .create();

    /**
     * 开始检测
     *
     * @param filePath
     * @param urls
     * @param errorUrls
     * @param urlTitleMap
     * @param logArea
     * @throws IOException
     */
    public static void startCheck(String filePath, Map<String, List<String>> urls, Map<String, List<String>> errorUrls, Map<String, List<String>> urlTitleMap, JTextArea logArea, String outputPath) throws IOException {
        if (StringUtils.isEmpty(filePath) || StringUtils.isEmpty(outputPath)) {
            log("请选择文件路径和文件输出路径...", logArea);
            return;
        }
        boolean is3y = false;
        initData(urls, errorUrls, urlTitleMap);
        if (filePath.endsWith(".3ylt")) {
            getUrlsFrom3Y(filePath, urls, urlTitleMap);
            is3y = true;
        } else {
            getUrlsFromJsonFile(filePath, urls);
        }

        // 创建 DesiredCapabilities 对象
        org.openqa.selenium.remote.DesiredCapabilities capabilities =
                org.openqa.selenium.remote.DesiredCapabilities.edge();

        // 设置无头模式参数
        java.util.Map<String, Object> edgeOptions = new java.util.HashMap<>();
        edgeOptions.put("args", java.util.Arrays.asList("--headless", "--disable-gpu"));
        capabilities.setCapability("ms:edgeOptions", edgeOptions);
        WebDriver driver = new EdgeDriver(capabilities);
        Runtime.getRuntime().addShutdownHook(new Thread(driver::quit));
        checkQuarkLinks(driver, urls, errorUrls, urlTitleMap, logArea, is3y, outputPath);
        checkBaiduLinks(driver, urls, errorUrls, urlTitleMap, logArea, is3y, outputPath);
        checkLanzouLinks(driver, urls, errorUrls, urlTitleMap, logArea, is3y, outputPath);
        checkXunLeiLinks(driver, urls, errorUrls, urlTitleMap, logArea, is3y, outputPath);

        logResult(is3y, errorUrls, urlTitleMap, logArea, outputPath);

        driver.quit();
    }

    /**
     * 初始化数据
     * @param urls
     * @param errorUrls
     * @param urlTitleMap
     */
    public static void initData(Map<String, List<String>> urls, Map<String, List<String>> errorUrls, Map<String, List<String>> urlTitleMap) {
        urls.clear();
        errorUrls.clear();
        urlTitleMap.clear();
    }

    /**
     * 检测夸克链接
     *
     * @param driver
     * @param urls
     * @param errorUrls
     * @param logArea
     * @param is3y
     */
    private static void checkQuarkLinks(WebDriver driver, Map<String, List<String>> urls, Map<String, List<String>> errorUrls, Map<String, List<String>> urlTitleMap, JTextArea logArea, boolean is3y, String outputPath) {
        List<String> quarkUls = urls.get("Quark");
        log("开始检测QuarkUrl,共有" + quarkUls.size() + "个URL", logArea);
        int urlIndex = 0;
        for (String url : quarkUls) {
            if (!SwingFrame.running) {
                log("终止检测，夸克网盘检测进度：" + urlIndex + "/" + quarkUls.size(), logArea);
                driver.quit();
                return;
            }
            urlIndex++;
            log("正在处理第" + urlIndex + "个URL: " + url, logArea);
            // 访问 URL
            driver.get(url);

            try {
                // 使用 WebDriverWait 等待页面加载，检查两种可能的元素
                WebDriverWait wait = new WebDriverWait(driver, 4);

                // 等待任意一个元素出现
                ExpectedCondition<Boolean> elementCondition = ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ShareError--content--38P8Js9")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.filename-text")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input.ant-input"))
                );

                wait.until(elementCondition);

                if (!driver.findElements(By.cssSelector("div.ShareError--content--38P8Js9")).isEmpty()) {
                    log("URL: " + url + " 链接失效!!!!!!", logArea);
                    errorUrls.computeIfAbsent("Quark", k -> new ArrayList<>()).add(url);
                } else if (!driver.findElements(By.cssSelector("div.filename-text")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                } else if (!driver.findElements(By.cssSelector("input.ant-input")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                }
            } catch (org.openqa.selenium.TimeoutException e) {
                log("URL: " + url + " 链接可能失效", logArea);
                errorUrls.computeIfAbsent("Quark", k -> new ArrayList<>()).add(url);
            }
        }
        log("Quark Url检测完毕", logArea);
    }

    /**
     * 检测百度链接
     *
     * @param driver
     * @param urls
     * @param errorUrls
     * @param logArea
     * @param is3y
     */
    private static void checkBaiduLinks(WebDriver driver, Map<String, List<String>> urls, Map<String, List<String>> errorUrls, Map<String, List<String>> urlTitleMap, JTextArea logArea, boolean is3y, String outputPath) {
        List<String> baiduUrls = urls.get("Baidu");
        log("开始检测BaiduUrl,共有" + baiduUrls.size() + "个URL", logArea);
        int urlIndex = 0;
        for (String url : baiduUrls) {
            if (!SwingFrame.running) {
                log("终止检测，百度网盘检测进度：" + urlIndex + "/" + baiduUrls.size(), logArea);
                driver.quit();
                return;
            }
            urlIndex++;
            log("正在处理第" + urlIndex + "个URL: " + url, logArea);
            // 访问 URL
            driver.get(url);

            try {
                // 使用 WebDriverWait 等待页面加载，检查两种可能的元素
                WebDriverWait wait = new WebDriverWait(driver, 8);

                // 等待任意一个元素出现
                ExpectedCondition<Boolean> elementCondition = ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.share-error")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.frame-main")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.module-share-header")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.verify-form"))
                );

                wait.until(elementCondition);

                if (!driver.findElements(By.cssSelector("div.share-error")).isEmpty()) {
                    log("URL: " + url + " 链接失效!!!!!!", logArea);
                    errorUrls.computeIfAbsent("Baidu", k -> new ArrayList<>()).add(url);
                } else if (!driver.findElements(By.cssSelector("div.frame-main")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                } else if (!driver.findElements(By.cssSelector("div.verify-form")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                }else if (!driver.findElements(By.cssSelector("div.module-share-header")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                }
            } catch (org.openqa.selenium.TimeoutException e) {
                log("URL: " + url + " 链接可能失效", logArea);
                errorUrls.computeIfAbsent("Baidu", k -> new ArrayList<>()).add(url);
            }
        }
        log("Baidu Url检测完毕", logArea);
    }

    private static void checkXunLeiLinks(WebDriver driver, Map<String, List<String>> urls, Map<String, List<String>> errorUrls, Map<String, List<String>> urlTitleMap, JTextArea logArea, boolean is3y, String outputPath) {
        List<String> xunLeiUls = urls.get("XunLei");
        log("开始检测XunLeiUrl,共有" + xunLeiUls.size() + "个URL", logArea);
        int urlIndex = 0;

        for (String url : xunLeiUls) {
            try {
                Thread.sleep(2000L);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (!SwingFrame.running) {
                log("终止检测，迅雷网盘检测进度：" + urlIndex + "/" + xunLeiUls.size(), logArea);
                driver.quit();
                return;
            }
            urlIndex++;
            log("正在处理第" + urlIndex + "个URL: " + url, logArea);
            // 访问 URL
            driver.get(url);

            try {
                // 使用 WebDriverWait 等待页面加载，检查两种可能的元素
                WebDriverWait wait = new WebDriverWait(driver, 4);

                // 等待任意一个元素出现
                ExpectedCondition<Boolean> elementCondition = ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.Share__statusInfo--mX6yI")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.SourceListItem__name--y6dVw")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.Share__passBody--to3mb"))
                );

                wait.until(elementCondition);

                if (!driver.findElements(By.cssSelector("div.Share__statusInfo--mX6yI")).isEmpty()){
                    log("URL: " + url + " 链接失效!!!!!!", logArea);
                    errorUrls.computeIfAbsent("XunLei", k -> new ArrayList<>()).add(url);
                } else if (!driver.findElements(By.cssSelector("div.SourceListItem__name--y6dVw")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                } else if (!driver.findElements(By.cssSelector("div.Share__passBody--to3mb")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                }
            } catch (org.openqa.selenium.TimeoutException e) {
                log("URL: " + url + " 链接可能失效", logArea);
                errorUrls.computeIfAbsent("XunLei", k -> new ArrayList<>()).add(url);
            }
        }
        log("XunLei Url检测完毕", logArea);
    }

    private static void checkLanzouLinks(WebDriver driver, Map<String, List<String>> urls, Map<String, List<String>> errorUrls, Map<String, List<String>> urlTitleMap, JTextArea logArea, boolean is3y, String outputPath) {
        List<String> lanZouUls = urls.get("LanZou");
        log("开始检测LanZouUrl,共有" + lanZouUls.size() + "个URL", logArea);
        int urlIndex = 0;
        for (String url : lanZouUls) {
            if (!SwingFrame.running) {
                log("终止检测，蓝奏网盘检测进度：" + urlIndex + "/" + lanZouUls.size(), logArea);
                driver.quit();
                return;
            }
            urlIndex++;
            log("正在处理第" + urlIndex + "个URL: " + url, logArea);
            // 访问 URL
            driver.get(url);

            try {
                // 使用 WebDriverWait 等待页面加载，检查两种可能的元素
                WebDriverWait wait = new WebDriverWait(driver, 4);

                // 等待任意一个元素出现
                ExpectedCondition<Boolean> elementCondition = ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.off0")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.filename-text")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.d")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input.input")),
                        ExpectedConditions.visibilityOfElementLocated(By.id("fileview")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.passwddiv-center")),
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.n_box"))
                );

                wait.until(elementCondition);

                if (!driver.findElements(By.cssSelector("div.d")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                } else if (!driver.findElements(By.cssSelector("div.filename-text")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                } else if (!driver.findElements(By.cssSelector("input.input")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                } else if (!driver.findElements(By.id("fileview")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                }else if (!driver.findElements(By.cssSelector("div.passwddiv-center")).isEmpty()) {
                    log("URL: " + url + " 链接有效", logArea);
                }else if (!driver.findElements(By.cssSelector("div.n_box")).isEmpty()){
                    log("URL: " + url + " 链接有效", logArea);
                }else if (!driver.findElements(By.cssSelector("div.off0")).isEmpty()) {
                    log("URL: " + url + " 链接失效!!!!!!", logArea);
                    errorUrls.computeIfAbsent("LanZou", k -> new ArrayList<>()).add(url);
                }
            } catch (org.openqa.selenium.TimeoutException e) {
                log("URL: " + url + " 链接可能失效", logArea);
                errorUrls.computeIfAbsent("LanZou", k -> new ArrayList<>()).add(url);
            }
        }
        log("LanZou Url检测完毕", logArea);
    }

    /**
     * 输入访问码并提交
     * @param driver
     * @param url
     */
    private static void inputAccessCode(WebDriver driver, String url) {
        if (url.matches(".*\\?[a-zA-Z0-9]{4}$")) {
            // 提取访问码（?后的四个字符）
            String accessCode = url.substring(url.length() - 4);
            inputAccessCodeAndSubmit(driver, accessCode);
        }
    }

    /**
     * 从3y文件中提取url
     * @param filePath
     * @param urls
     * @param urlTitleMap
     */
    private static void getUrlsFrom3Y(String filePath, Map<String, List<String>> urls, Map<String, List<String>> urlTitleMap) {
        YYYPost response = readJsonToYYYPost(filePath);
        List<YYY> yyyList = Optional.ofNullable(response.getObj()).orElse(Collections.emptyList());
        for (YYY yyy : yyyList) {
            String json = gson.toJson(yyy);
            List<String> quarkUrlList = readJsonToQuarkUrls(json);
            quarkUrlList = urlDeWeight(quarkUrlList);
            quarkUrlList.forEach(url -> {
                urls.computeIfAbsent("Quark", k -> new ArrayList<>()).add(url);
                urlTitleMap.computeIfAbsent(url, k -> new ArrayList<>()).add(yyy.getTitle());
            });
            List<String> baiduUrlList = readJsonToBaiduUrls(json);
            baiduUrlList = urlDeWeight(baiduUrlList);
            baiduUrlList.forEach(url -> {
                urls.computeIfAbsent("Baidu", k -> new ArrayList<>()).add(url);
                urlTitleMap.computeIfAbsent(url, k -> new ArrayList<>()).add(yyy.getTitle());
            });

            List<String> xunleiUrlList = readJsonToXunLeiUrls(json);
            xunleiUrlList = urlDeWeight(xunleiUrlList);
            xunleiUrlList.forEach(url -> {
                urls.computeIfAbsent("XunLei", k -> new ArrayList<>()).add(url);
                urlTitleMap.computeIfAbsent(url, k -> new ArrayList<>()).add(yyy.getTitle());
            });

            List<String> lanZouUrlList = readJsonToLanZouUrls(json);
            lanZouUrlList = urlDeWeight(lanZouUrlList);
            lanZouUrlList.forEach(url -> {
                urls.computeIfAbsent("LanZou", k -> new ArrayList<>()).add(url);
                urlTitleMap.computeIfAbsent(url, k -> new ArrayList<>()).add(yyy.getTitle());
            });
        }
    }

    /**
     * 从文件中提取url
     * @param filePath
     * @param urls
     * @throws IOException
     */
    private static void getUrlsFromJsonFile(String filePath, Map<String, List<String>> urls) throws IOException {
        String jsonContent = new String(java.nio.file.Files.readAllBytes(
                java.nio.file.Paths.get(filePath)
        ));
        urls.computeIfAbsent("Quark", k -> new ArrayList<>()).addAll(urlDeWeight(readJsonToQuarkUrls(jsonContent)));
        urls.computeIfAbsent("Baidu", k -> new ArrayList<>()).addAll(urlDeWeight(readJsonToBaiduUrls(jsonContent)));
        urls.computeIfAbsent("XunLei", k -> new ArrayList<>()).addAll(urlDeWeight(readJsonToXunLeiUrls(jsonContent)));
        urls.computeIfAbsent("LanZou", k -> new ArrayList<>()).addAll(urlDeWeight(readJsonToLanZouUrls(jsonContent)));
    }

    /**
     * 从 JSON 中提取 Quark URL
     * @param jsonStr
     * @return
     */
    private static List<String> readJsonToQuarkUrls(String jsonStr) {
        List<String> urls = new ArrayList<>();
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "(https://pan\\.quark\\.cn/s/[A-Za-z0-9]+)(\\?pwd=[A-Za-z0-9]+)?(.{0,15}提取码.[A-Za-z0-9]{4})?"
        );
        java.util.regex.Matcher matcher = pattern.matcher(jsonStr);

        while (matcher.find()) {
            String matchedUrl = matcher.group(1);
            if (matchedUrl != null && !matchedUrl.isEmpty()) {
                // 获取 ?pwd= 分组内容，如果存在
                String pwdGroup = matcher.group(2);
                // 获取 提取码后的 4 个字符
                String extractionCode = matcher.group(3);

                // 如果有 ?pwd=，直接添加 URL
                if (pwdGroup != null && !pwdGroup.isEmpty()) {
                    urls.add(matchedUrl+pwdGroup);
                } else if (extractionCode != null && !extractionCode.isEmpty()) {
                    // 提取提取码后的 4 个字符
                    String code = extractionCode.substring(extractionCode.indexOf("提取码") + 4, extractionCode.length());
                    // 拼接成新的 URL 格式
                    String finalUrl = matchedUrl + "?pwd=" + code;
                    urls.add(finalUrl);
                } else {
                    urls.add(matchedUrl);
                }
            }
        }
        return urls;
    }

    /**
     * 从 JSON 中提取 Baidu URL
     * @param jsonStr
     * @return
     */
    private static List<String> readJsonToBaiduUrls(String jsonStr) {
        List<String> urls = new ArrayList<>();
        java.util.regex.Pattern basePattern = java.util.regex.Pattern.compile(
                "https://pan.baidu.com/[^\\<\\s\\\\^\\u4e00-\\u9fa5]+"
        );
        java.util.regex.Matcher baseMatcher = basePattern.matcher(jsonStr);
        while (baseMatcher.find()) {
            String matchedUrl = baseMatcher.group(0);
            if (matchedUrl != null && !matchedUrl.isEmpty()) {
                urls.add(matchedUrl);
            }
        }

        java.util.regex.Pattern pwdPattern = java.util.regex.Pattern.compile(
                "(https://pan.baidu.com/[^\\s\\<]+).?提取码:.?([A-Za-z0-9]{4})"
        );
        java.util.regex.Matcher pwdMatcher = pwdPattern.matcher(jsonStr);
        while (pwdMatcher.find()) {
            String baseUrl = pwdMatcher.group(1);
            String pwdGroup = pwdMatcher.group(2);
            if (baseUrl != null && !baseUrl.isEmpty() && pwdGroup != null && !pwdGroup.isEmpty()) {
                if (!baseUrl.contains("?pwd")) {
                    String finalUrl = baseUrl + "?pwd=" + pwdGroup;
                    urls.add(finalUrl);
                } else {
                    urls.add(baseUrl);
                }
            }
        }
        return urls;
    }

    /**
     * 从 JSON 中提取 Lanzou URL
     * @param jsonStr
     * @return
     */
    private static List<String> readJsonToLanZouUrls(String jsonStr) {
        List<String> urls = new ArrayList<>();
        java.util.regex.Pattern basePattern = java.util.regex.Pattern.compile(
                "https://[A-Za-z0-9]+.lanzou..com/[^\\<\\s\\\\^\\u4e00-\\u9fa5]+"
        );
        java.util.regex.Matcher baseMatcher = basePattern.matcher(jsonStr);
        while (baseMatcher.find()) {
            String matchedUrl = baseMatcher.group(0);
            if (matchedUrl != null && !matchedUrl.isEmpty()) {
                urls.add(matchedUrl);
            }
        }
        return urls;
    }

    /**
     * 从 JSON 中提取 XunLei URL
     * @param jsonStr
     * @return
     */
    private static List<String> readJsonToXunLeiUrls(String jsonStr) {
        List<String> urls = new ArrayList<>();
        java.util.regex.Pattern basePattern = java.util.regex.Pattern.compile(
                "https://pan.xunlei.com/s/[^\\<\\s\\\\^\\u4e00-\\u9fa5]+"
        );
        java.util.regex.Matcher baseMatcher = basePattern.matcher(jsonStr);
        while (baseMatcher.find()) {
            String matchedUrl = baseMatcher.group(0);
            if (matchedUrl != null && !matchedUrl.isEmpty()) {
                urls.add(matchedUrl);
            }
        }
        return urls;
    }


    /**
     * 读取 JSON 文件并转换为3Y实体类对象
     * @param jsonPath
     * @return
     */
    private static YYYPost readJsonToYYYPost(String jsonPath) {
        try {
            // 读取 JSON 文件内容
            String jsonContent = new String(java.nio.file.Files.readAllBytes(
                    java.nio.file.Paths.get(jsonPath)
            ));
            // 创建 Gson 对象
            Gson gson = new Gson();

            // 将 JSON 转换为实体类对象
            return gson.fromJson(jsonContent, YYYPost.class);
        } catch (Exception e) {
            System.err.println("解析 JSON 文件时发生错误: " + e.getMessage());
            return null;
        }
    }

    /**
     * Url去重
     * @param urlList
     * @return
     */
    private static  List<String> urlDeWeight(List<String> urlList) {
        // 使用 Stream 去重
        urlList = urlList.stream().distinct().collect(Collectors.toList());
        // 使用 Map 来存储基础 URL 和对应的带 ?pwd 的 URL
        Map<String, String> urlMap = new HashMap<>();

        // 遍历 urlList，将 URL 按照基础 URL 分类
        for (String url : urlList) {
            String baseUrl = url.split("\\?pwd=")[0];  // 获取基础 URL，即去除 ?pwd 后的部分
            if (url.contains("?pwd=")) {
                // 如果 URL 包含 ?pwd=，则优先保存带 ?pwd 的版本
                urlMap.put(baseUrl, url);
            } else {
                // 如果 URL 不包含 ?pwd=，且还没有这个基础 URL，则添加它
                urlMap.putIfAbsent(baseUrl, url);
            }
        }
        // 从 Map 中提取所有最终保留的 URL
        return new ArrayList<>(urlMap.values());
    }

    /**
     * 输入访问码并提交
     * @param driver
     * @param accessCode
     */
    private static void inputAccessCodeAndSubmit(WebDriver driver, String accessCode) {
        try {
            // 等待页面加载完成
            WebDriverWait wait = new WebDriverWait(driver, 10);

            // 根据class属性定位input元素
            WebElement inputElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input.ant-input"))
            );
            // 清空输入框并输入指定字符
            inputElement.clear();
            inputElement.sendKeys(accessCode);
            // 定位并点击提交按钮
            WebElement submitButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.cssSelector("button.ShareReceivePC--submit-btn--1tyQVhs"))
            );
            submitButton.click();
        } catch (Exception e) {
            System.err.println("输入访问码或点击提交按钮时发生错误: " + accessCode);
        }
    }

    /**
     * 日志框打印日志
     * @param log
     * @param logArea
     */
    public static void log(String log, JTextArea logArea) {
        logArea.append(log + "\n");
    }

    /**
     * 打印结果
     * @param is3y
     * @param errorUrls
     * @param urlTitleMap
     * @param logArea
     */
    private static void logResult(boolean is3y, List<String> errorUrls, Map<String, String> urlTitleMap, JTextArea logArea) {
        if (!errorUrls.isEmpty()) {
            if (is3y) {
                errorUrls.forEach(url -> log("失效链接" + url + "  标题:" + urlTitleMap.get(url), logArea));
            } else {
                errorUrls.forEach(url -> log("失效链接:" + url, logArea));
            }
        } else {
            log("所有链接均有效", logArea);
        }
    }

    /**
     * 打印结果并存放
     *
     * @param errorUrlsMap
     * @param urlTitleMap
     * @param logArea
     * @param outputPath
     */
    private static void logResult(boolean is3y, Map<String, List<String>> errorUrlsMap, Map<String, List<String>> urlTitleMap, JTextArea logArea, String outputPath) {
        if (!errorUrlsMap.isEmpty()) {
            String fileName = "链接检测结果" + java.time.LocalDate.now().toString().replace("-", "") + System.currentTimeMillis() + ".txt";
            java.io.File outputFile = new java.io.File(outputPath, fileName);


            try (java.io.OutputStreamWriter writer = new java.io.OutputStreamWriter(
                    new java.io.FileOutputStream(outputFile), java.nio.charset.StandardCharsets.UTF_8)) {
                if (is3y) {
                    for (Map.Entry<String, List<String>> entry : errorUrlsMap.entrySet()) {
                        List<String> errorUrls = entry.getValue();
                        //去重
                        errorUrls = errorUrls.stream()
                                .distinct()
                                .collect(Collectors.toList());
                        for (String url : errorUrls) {
                            List<String> titles = urlTitleMap.get(url);
                            for (String title : titles) {
                                String logMessage = entry.getKey() + "网盘失效链接" + url + "  标题:" + title;
                                log(logMessage, logArea);
                                writer.write(logMessage + "\n");
                            }
                        }
                    }
                } else {
                    for (Map.Entry<String, List<String>> entry : errorUrlsMap.entrySet()) {
                        List<String> errorUrls = entry.getValue();
                        log(entry.getKey() + "网盘链接检测结果", logArea);
                        writer.write(entry.getKey() + "网盘链接检测结果\n");
                        for (String url : errorUrls) {
                            String logMessage = "失效链接:" + url;
                            log(logMessage, logArea);
                            writer.write(logMessage + "\n");
                        }
                    }
                }
                log("检测结果已保存到: " + outputFile.getAbsolutePath(), logArea);
            } catch (IOException e) {
                log("保存检测结果失败: " + e.getMessage(), logArea);
            }
        } else {
            log("所有链接均有效, 无需保存检测结果", logArea);
        }
    }

    public static void config(JTextArea logArea) {
        try {
            // 从JAR包中提取驱动文件到临时目录
            java.io.InputStream driverStream = CheckLinks.class.getResourceAsStream("/edge_driver/msedgedriver.exe");
            if (driverStream != null) {
                java.nio.file.Path tempDriver = java.nio.file.Files.createTempFile("msedgedriver", ".exe");
                java.nio.file.Files.copy(driverStream, tempDriver, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                tempDriver.toFile().deleteOnExit(); // 程序退出时删除临时文件
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        java.nio.file.Files.deleteIfExists(tempDriver);
                    } catch (Exception e) {
                        // 静默处理删除异常
                    }
                }));
                System.setProperty("webdriver.edge.driver", tempDriver.toString());
            } else {
                log("找不到msedgedriver.exe文件", logArea);
            }
        } catch (Exception e) {
            log("提取驱动文件失败: " + e.getMessage(), logArea);
        }
    }
}
