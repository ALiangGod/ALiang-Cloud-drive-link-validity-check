package com.aliang.checkLinks.common;

import javax.swing.*;
import java.net.URL;


public class Utils {
    public static void setIcon(JFrame frame, String iconPath) {
        URL iconURL = Utils.class.getResource(iconPath);
        ImageIcon icon = new ImageIcon(iconURL);
        frame.setIconImage(icon.getImage());
    }
}
