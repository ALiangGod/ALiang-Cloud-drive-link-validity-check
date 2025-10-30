package com.aliang.checkLinks;



import com.aliang.checkLinks.common.Utils;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.aliang.checkLinks.CheckLinks.log;

public class SwingFrame {
    private static String filePath = "";
    private static String outputPath = "";
    private static Map<String, List<String>> urls = new HashMap<>();
    private static Map<String, List<String>> errorUrls = new HashMap<>();
    private static Map<String, List<String>> urlTitleMap = new HashMap<>();
    public static volatile boolean running = true;
    private static JTextArea logArea = new JTextArea();//日志框
    private static Thread checkThread = null;
    public static void main(String[] args) {
        JFrame checkLinksFrame = new JFrame("链接检测工具");
        CheckLinks.config(logArea);
        createCheckLinksUI(checkLinksFrame);
    }

    private static void createCheckLinksUI(JFrame checkLinksFrame) {
        checkLinksFrame.setSize(718, 645);  // 固定窗口大小
        checkLinksFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Utils.setIcon(checkLinksFrame, "/background.jpg");

        // 创建面板
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());

        //创建控制面板
        JPanel controlPanel = new JPanel() {
            // 重写 paintComponent 方法来设置背景图片
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    // 获取背景图片并绘制
                    URL background = Utils.class.getResource("/bj.png");
                    Image img = ImageIO.read(background);
                    g.drawImage(img, 0, 0, 700, 120, this); // 直接指定绘制区域为700x600
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // 重写 getPreferredSize 方法，确保面板有固定的首选大小
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(700, 120);
            }

            // 重写 getMinimumSize 方法
            @Override
            public Dimension getMinimumSize() {
                return new Dimension(700, 120);
            }

            // 重写 getMaximumSize 方法
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(700, 120);
            }
        };
        controlPanel.setLayout(new GridBagLayout());
        // 创建文本框1
        JTextField fileTextField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintComponent(g2d);
                g2d.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintBorder(g2d);
                g2d.dispose();
            }
        };
        fileTextField.setPreferredSize(new Dimension(300, 24));
        fileTextField.setText(filePath);

        // 创建选择文件的按钮1
        JButton chooseFileButton = new JButton("选择文件") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        chooseFileButton.setPreferredSize(new Dimension(85, 24));
        // 创建文本框2
        JTextField pathTxtField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintComponent(g2d);
                g2d.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintBorder(g2d);
                g2d.dispose();
            }
        };
        pathTxtField.setPreferredSize(new Dimension(300, 24));
        pathTxtField.setText(outputPath);

        // 创建选择文件的按钮2
        JButton choosePathButton = new JButton("选择路径") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        choosePathButton.setPreferredSize(new Dimension(85, 24));
        chooseFileButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                int result = fileChooser.showOpenDialog(checkLinksFrame);  // 打开文件选择对话框
                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    fileTextField.setText(selectedFile.getAbsolutePath());  // 将文件路径赋值给文本框1
                    filePath = selectedFile.getAbsolutePath();
                }
            }
        });

        choosePathButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); // 设置只能选择目录
                int result = fileChooser.showOpenDialog(checkLinksFrame);  // 打开文件夹选择对话框
                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedDirectory = fileChooser.getSelectedFile();
                    pathTxtField.setText(selectedDirectory.getAbsolutePath());  // 将文件夹路径赋值给文本框2
                    outputPath = selectedDirectory.getAbsolutePath();
                }
            }
        });

        // 创建一个水平的面板来放置文本框和按钮
        JPanel fileChoosePanel = new JPanel();
        fileChoosePanel.setOpaque(false); // 设置为透明
        fileChoosePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0)); // 水平布局，文本框和按钮之间有10像素间隔
        fileChoosePanel.add(fileTextField);
        fileChoosePanel.add(chooseFileButton);

        JPanel pathChoosePanel = new JPanel();
        pathChoosePanel.setOpaque(false);
        pathChoosePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0)); // 水平布局，文本框和按钮之间有10像素间隔
        pathChoosePanel.add(pathTxtField);
        pathChoosePanel.add(choosePathButton);

        GridBagConstraints controlGBC = new GridBagConstraints();
        controlGBC.gridx = 0;
        controlGBC.gridy = 0;
        controlGBC.anchor = GridBagConstraints.NORTHWEST;
        controlGBC.insets = new Insets(0, 0, 0, 0);
        controlGBC.weighty = 0; // 关键：设置weighty为0，避免垂直方向拉伸
        controlPanel.add(fileChoosePanel, controlGBC);

        controlGBC.gridy = 1;
        controlGBC.insets = new Insets(10, 0, 0, 0);
        controlGBC.weighty = 0; // 关键：给第二个组件设置weighty=1，将其余空间分配给它
        controlPanel.add(pathChoosePanel, controlGBC);

        // 开始检测按钮
        JButton startButton = new JButton("开始检测") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        startButton.setPreferredSize(new Dimension(85, 24));

        // 终止检测按钮
        JButton stopButton = new JButton("终止检测") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.65f)); // 60%透明度
                super.paintComponent(g2d);
                g2d.dispose();
            }
        };
        stopButton.setPreferredSize(new Dimension(85, 24));

        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 50, 0)); // 水平布局，按钮之间间隔50px
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);

        // 添加按钮面板到主面板
        controlGBC.gridy = 2;
        controlGBC.insets = new Insets(10, 0, 0, 0); // 距离上方元素30px间隔
        controlGBC.weighty = 0; // 不拉伸
        controlPanel.add(buttonPanel, controlGBC);

        //创建日志面板
        JPanel logPanel = new JPanel();
        logPanel.setLayout(new BorderLayout()); // 使用边界布局

        // 创建一个 JTextArea 来显示日志
        logArea.setEditable(false);  // 禁止编辑
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        // 将 JTextArea 放入 JScrollPane，自动带滚动条
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(700, 480)); // 设置滚动区域大小

        // 为日志区域添加右键菜单
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem clearMenuItem = new JMenuItem("清除日志");
        clearMenuItem.addActionListener(e -> logArea.setText(""));
        popupMenu.add(clearMenuItem);

        // 添加鼠标监听器以显示右键菜单
        logArea.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                maybeShowPopup(e);
            }

            public void mouseReleased(java.awt.event.MouseEvent e) {
                maybeShowPopup(e);
            }

            private void maybeShowPopup(java.awt.event.MouseEvent e) {
                if (e.isPopupTrigger()) {
                    popupMenu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });


        // 给 logPanel 设置灰色边界线
        logPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        // 将 scrollPane 添加到 logPanel
        logPanel.add(scrollPane, BorderLayout.CENTER);

        log("请选择包含链接的文本文件...", logArea);
        log("请选择输出结果路径...", logArea);

        GridBagConstraints panelGBC = new GridBagConstraints();
        panelGBC.gridx = 0;
        panelGBC.gridy = 0;
        panelGBC.anchor = GridBagConstraints.NORTHWEST;
        panelGBC.insets = new Insets(0, 0, 0, 0);
        panelGBC.weighty = 0; // 关键：设置weighty为0，避免垂直方向拉伸
        panel.add(controlPanel, panelGBC);
        panelGBC.gridy = 1;
        panelGBC.insets = new Insets(0, 0, 0, 0);
        panelGBC.weighty = 1; // 关键：给第二个组件设置weighty=1，将其余空间分配给它
        panel.add(logPanel, panelGBC);

        // 开始结束检测
        startButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // 检查是否已经有线程在运行
                if (checkThread != null && checkThread.isAlive()) {
                    log("检测任务正在进行中，请等待完成或点击终止检测按钮", logArea);
                    return;
                }

                // 创建并启动新线程执行检测任务
                checkThread = new Thread(() -> {
                    try {
                        running = true;
                        CheckLinks.startCheck(filePath, urls, errorUrls, urlTitleMap, logArea, outputPath);
                    } catch (IOException ex) {
                        log("出错了! 请联系开发人员...", logArea);
                    } finally {
                        // 确保线程结束后清理引用
                        checkThread = null;
                    }
                });

                // 设置为守护线程，确保主线程关闭时该线程也会被终止
                checkThread.setDaemon(true);
                checkThread.start();
            }
        });

        stopButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                running = false;
            }
        });

        // 设置面板居中
        checkLinksFrame.add(panel);
        checkLinksFrame.setLocationRelativeTo(null); // 窗口居中显示
        checkLinksFrame.setVisible(true);
    }

}
