
package autoclicer;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Color;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.AWTException;
import java.awt.FlowLayout;
import java.awt.Robot;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;      // Для получения текущего времени часы:минуты:секунды
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import java.awt.Dimension;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JOptionPane;

import java.awt.BorderLayout;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.awt.Dimension;
import java.awt.Font;


class GlobalStopListener implements NativeKeyListener {

    public static void init() {
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.OFF);
        logger.setUseParentHandlers(false);

        try {
            System.setProperty("jnativehook.lib.path", System.getProperty("java.io.tmpdir"));
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeKeyListener(new GlobalStopListener());
        } catch (NativeHookException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        int code = e.getKeyCode();
        int modifiers = e.getModifiers();

        // Остановка по F6 (не перехватывается Windows)
        if (code == NativeKeyEvent.VC_F6) {
            Comand.requestStop();
            System.out.println("СТОП по F6!");
        }

        // Остановка по Ctrl + Esc
        boolean isCtrlDown = (modifiers & NativeKeyEvent.CTRL_MASK) != 0;
        if (isCtrlDown && code == NativeKeyEvent.VC_ESCAPE) {
            Comand.requestStop();
            System.out.println("СТОП по Ctrl+Esc!");
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {}

    @Override
    public void nativeKeyTyped(NativeKeyEvent e) {}
}






class prost{
    public int perevod(String a){
        switch (a) {
            case "left":
                return InputEvent.BUTTON1_DOWN_MASK;
            case "right":
                return InputEvent.BUTTON3_DOWN_MASK;
            case "midle":
                return InputEvent.BUTTON2_DOWN_MASK;
            case "W":
                return KeyEvent.VK_W;
            case "A":
                return KeyEvent.VK_A;
            case "S":
                return KeyEvent.VK_S;
            case "D":
                return KeyEvent.VK_D;
            default:
                throw new AssertionError();
        }
    }
        public String obratno(int code) {
        switch (code) {
            case 0: return "Курсор (Move)";
            case InputEvent.BUTTON1_DOWN_MASK: return "ЛКМ (left)";
            case InputEvent.BUTTON3_DOWN_MASK: return "ПКМ (right)";
            case InputEvent.BUTTON2_DOWN_MASK: return "СКМ (midle)";
            case KeyEvent.VK_W: return "Клавиша W";
            case KeyEvent.VK_A: return "Клавиша A";
            case KeyEvent.VK_S: return "Клавиша S";
            case KeyEvent.VK_D: return "Клавиша D";
            default: return "Код: " + code;
        }
    }





}





class Comand  implements Runnable{
    static volatile boolean stopRequested = false;
    static  int colc=0;
    int colpr,once;
    String name;
    int colpovtcom;
    static ArrayList<Comand> listcolCom = new ArrayList<>();
    ArrayList<Procesclic> listprocvCom = new ArrayList<>();
    Procesclic[] mproc;
    public Comand(int a,String name) {
        colc++;
        colpr=a;
        this.name=name;
        listcolCom.add(this);
        
        for (int i = 0; i < a; i++) {
            listprocvCom.add(null);
        }
    }
    
        public static void requestStop() {
             stopRequested = true;
        }

        public static void resetStop() {
            stopRequested = false;
        }


    
    public static  Comand getnomComand(int a){
        return listcolCom.get(a);

    }
    public static void deleteComand(String name){
        for(int i=0;i<listcolCom.size();i++)
            if(listcolCom.get(i)==poiskponazv(name)){
                listcolCom.remove(i);
                colc--;
            }
    }
    public void setonce(int a){
        once=a;

    }


    public static  Comand poiskponazv(String a){
        for (int i=0;i<listcolCom.size();i++) {
            if(listcolCom.get(i).name.equals(a))
            return listcolCom.get(i);
        }
        return null ;
        
    }
    void set(int co, Procesclic m){
        
        listprocvCom.set(co,m);

    }
    public void run(){
        for(int i1=0;i1<once;i1++)
        if(listcolCom!=null)
        for(int i=0;i<colpr  ;i++){
            if (Comand.stopRequested) {
                    break;
                }
                if (listprocvCom.get(i) != null) {
                    listprocvCom.get(i).run();
                }
        }
        else{

        }


    }
    
    
}




class Procesclic implements Runnable{
    static ArrayList<Procesclic> list = new ArrayList<>();
    boolean bool;
    int x,y;
    String name;
    static int colproc=0;
    int time,col;
    int type=0;
    int delayrel,delayder;
    static Robot sharedRobot;
    static {
        try {
            sharedRobot = new Robot();
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }
    //delayfirst, count, selectedType,name,timeder,relax
    Procesclic(int delayfirst,int co, int ty,String na,int timeder,int relax){
        list.add(this);
        colproc++;
        type=ty;
        col=co;
        time=delayfirst;
        delayrel=relax;
        name=na;
        delayder=timeder;
    }
    Procesclic(int a,int b,String name1){
        x=a;
        y=b;
        name=name1;
        list.add(this);
    }
    public static void deleteProcess(Procesclic a){
        for(int i=0;i<list.size();i++)
            if(list.get(i)==a)
                list.remove(i);
    }
    public static  Procesclic getlink(String name){
        for(int i=0;i<list.size();i++){
            if(list.get(i).name.equals(name))
                return list.get(i);
        }
        return null;
    }
    public static  Procesclic getnomproces(int a){
        return list.get(a);

    }
    public int getcolproces1(int a){
        return list.get(a).colproc;

    }
    void set(int ti,int co, int ty){
        type=ty;
        col=co;
        time=ti;

    }
    public void run(){
        
                    
                    sharedRobot.delay(time);
                    
                    bool =(type == InputEvent.BUTTON1_DOWN_MASK || 
                               type == InputEvent.BUTTON2_DOWN_MASK || 
                               type == InputEvent.BUTTON3_DOWN_MASK);


                    if(bool && type!=0){
                        for (int i = 0; i < col; i++) {
                            if(Comand.stopRequested!=false)
                                break;
                            sharedRobot.mousePress(type);
                            sharedRobot.delay(delayder);
                            sharedRobot.mouseRelease(type);
                            sharedRobot.delay(delayrel);
                            if(Comand.stopRequested!=false)
                                break;
                        }
                    } else{
                        if(type!=0){
                            for (int i = 0; i < col ; i++) {
                                if(Comand.stopRequested!=false)
                                    break;
                                sharedRobot.keyPress(type);
                                sharedRobot.delay(delayder);
                                sharedRobot.keyRelease(type);
                                sharedRobot.delay(delayrel);
                                if(Comand.stopRequested!=false)
                                    break;
                            }
                        } else{
                            if (x >= 0 && y >= 0) {
                                if(Comand.stopRequested==false)
                                    
                                sharedRobot.mouseMove(x, y);
                            }
                        }
                    }
                
            
    }


}



class Updater {
    private static final String CURRENT_VERSION = "v1.0.0";
    private static final String REPO = "Panimax/MaxClicker";
    public static volatile boolean updateReady = false;

    public static void checkAndDownload(JButton updateBtn) {
        new Thread(() -> {
            try {
                HttpClient client = HttpClient.newBuilder()
                        .followRedirects(HttpClient.Redirect.ALWAYS)
                        .build();

                // Исправленный адрес GitHub API
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://github.com" + REPO + "/releases/latest"))
                        .header("Accept", "application/vnd.github.v3+json")
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                String json = response.body();

                String latestVersion = extractValue(json, "\"tag_name\":\"", "\"");

                if (latestVersion != null && !latestVersion.equals(CURRENT_VERSION)) {
                    String downloadUrl = extractValue(json, "\"browser_download_url\":\"", "\"");
                    if (downloadUrl != null) {
                        HttpRequest downloadReq = HttpRequest.newBuilder().uri(URI.create(downloadUrl)).build();
                        // Скачиваем новый .exe файл во временный файл
                        client.send(downloadReq, HttpResponse.BodyHandlers.ofFile(Path.of("MaxClicker_new.exe")));
                        updateReady = true;

                        javax.swing.SwingUtilities.invokeLater(() -> {
                            updateBtn.setText("Обновить до " + latestVersion);
                            updateBtn.setVisible(true);
                        });
                    }
                }
            } catch (Exception e) {
                System.out.println("Ошибка проверки обновлений: " + e.getMessage());
            }
        }).start();
    }

    public static void installUpdate(boolean restart) {
        if (!updateReady) return;
        try {
            // Запускаем обновлённый MaxClicker.exe после замены
            String restartCmd = restart ? "start \"\" \"MaxClicker.exe\"\r\n" : "";
            String batScript = "@echo off\r\n" +
                    "timeout /t 2 /nobreak > nul\r\n" +
                    "move /y \"MaxClicker_new.exe\" \"MaxClicker.exe\"\r\n" +
                    restartCmd +
                    "del \"%~f0\"\r\n";

            Files.writeString(Path.of("update.bat"), batScript);
            new ProcessBuilder("cmd", "/c", "start", "/min", "update.bat").start();
            if (restart) {
                System.exit(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String extractValue(String text, String start, String end) {
        int s = text.indexOf(start);
        if (s == -1) return null;
        s += start.length();
        int e = text.indexOf(end, s);
        return (e == -1) ? null : text.substring(s, e);
    }
}








public class Autoclicer {

    // Создаст папку C:\Users\ИмяПользователя\MaxClickerData на любом ПК
    static final String DATA_DIR = System.getProperty("user.home") + File.separator + "MaxClickerData";
    static final String PROC_FILE = DATA_DIR + File.separator + "processes.txt";
    static final String COM_FILE = DATA_DIR + File.separator + "comands.txt";


        public static void saveProcess(Procesclic p) {
        try (FileWriter writer = new FileWriter(PROC_FILE, true)) {
            writer.write(p.name + ";" + p.time + ";" + p.col + ";" + p.type + ";" + p.delayder + ";" + p.delayrel + ";" + p.x + ";" + p.y + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void rewriteAllProcesses() {
        try (FileWriter writer = new FileWriter(PROC_FILE)) {
            for (Procesclic p : Procesclic.list) {
                writer.write(p.name + ";" + p.time + ";" + p.col + ";" + p.type + ";" + p.delayder + ";" + p.delayrel + ";" + p.x + ";" + p.y + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Сохранение одной команды в файл Comands.txt
    public static void saveComand(Comand k) {
        try (FileWriter writer = new FileWriter(COM_FILE, true)) {
            String line = k.name;
            for (Procesclic p : k.listprocvCom) {
                if(p!=null)
                    line = line + ";" + p.name;
                    else
                    line = line + ";" + "null";
            }
            writer.write(line + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
        public static void rewriteComand() {
        try (FileWriter writer = new FileWriter(COM_FILE)) {
            Comand f;
            
            for(int i=0;i<Comand.colc;i++){
                f=Comand.getnomComand(i);
                String line = f.name;
                for (Procesclic p : f.listprocvCom) {
                    if(p!=null)
                    line = line + ";" + p.name;
                    else
                    line = line + ";" + "null";
                }
                writer.write(line + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Загрузка всех процессов и команд в списки при старте программы
    public static void loadAll() {
        File dir = new File(DATA_DIR);
    if (!dir.exists()) {
        dir.mkdirs();
    }

        File procFile = new File(PROC_FILE);
        if (procFile.exists()) {
            try (Scanner scanner = new Scanner(procFile)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split(";");
                    String name = parts[0];
                    int time = Integer.parseInt(parts[1]);
                    int col = Integer.parseInt(parts[2]);
                    int type = Integer.parseInt(parts[3]);
                    int delayder = Integer.parseInt(parts[4]);
                    int delayrel = Integer.parseInt(parts[5]);
                    int x=Integer.parseInt(parts[6]);
                    int y=Integer.parseInt(parts[7]);
                    // Создаём объект заново (конструктор сам добавит его в Procesclic.list)
                    if(type==0){
                        new Procesclic(x,y,name);
                    } else{
                    new Procesclic(time, col, type, name,delayder,delayrel);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        File comFile = new File(COM_FILE);
        if (comFile.exists()) {
            try (Scanner scanner = new Scanner(comFile)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split(";");
                    String comName = parts[0];
                    Comand k = new Comand(parts.length - 1, comName);

                    // Ищем сохранённые процессы по их именам и добавляем в команду
                    for (int i = 1; i < parts.length; i++) {
                        String targetProcName = parts[i];
                        for (Procesclic p : Procesclic.list) {
                            if (p.name.equals(targetProcName)) {
                                k.listprocvCom.set(i-1,p);
                                break;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Модели для трёх таблиц (Процессы кликов, Перемещения мыши и Команды)
    static DefaultTableModel procTableModel;
    static DefaultTableModel mouseTableModel;
    static DefaultTableModel comTableModel;

    // Метод полного обновления данных во всех таблицах
    public static void updateTables() {
        if (procTableModel == null || mouseTableModel == null || comTableModel == null) return;

        // 1. Очищаем таблицы процессов и мышки
        procTableModel.setRowCount(0);
        mouseTableModel.setRowCount(0);
        prost converter = new prost();

        for (Procesclic p : Procesclic.list) {
            if (p.type == 0) {
                // Если это перемещение курсора — добавляем в таблицу мышки
                mouseTableModel.addRow(new Object[]{
                    p.name,
                    p.x,
                    p.y
                });
            } else {
                // Если это клики или клавиши — добавляем в таблицу процессов
                String actionName = converter.obratno(p.type);
                procTableModel.addRow(new Object[]{
                    p.name,
                    actionName,
                    p.col,
                    p.time + " мс",
                    p.delayder + " мс",
                    p.delayrel + " мс"
                });
            }
        }

        // 2. Очищаем и заполняем таблицу команд
        comTableModel.setRowCount(0);
        for (Comand c : Comand.listcolCom) {
            StringBuilder steps = new StringBuilder();
            for (int i = 0; i < c.listprocvCom.size(); i++) {
                Procesclic step = c.listprocvCom.get(i);
                steps.append(i + 1).append(") ")
                     .append(step != null ? step.name : "[пусто]");
                if (i < c.listprocvCom.size() - 1) steps.append("  ->  ");
            }
            comTableModel.addRow(new Object[]{
                c.name,
                c.colpr,
                steps.toString()
            });
        }
    }















    
    public static void main(String[] args) {

        GlobalStopListener.init();
        loadAll();
        





        JFrame window1=new JFrame();
        window1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window1.setTitle("MaxClicker");
        window1.setSize(600,600);
        window1.setLayout(new java.awt.BorderLayout(15, 15)); // отступы 15px между зонами
        window1.setMinimumSize(new Dimension(800, 600));
       
        // Разворачиваем окно на весь экран
        window1.setExtendedState(JFrame.MAXIMIZED_BOTH);




                // 1. Ищем картинку fon.jpg внутри программы
                // Ищем фон (поддерживает и .jpg, и .png внутри .jar и в папках проекта)
        String[] resourcePaths = {"/fon.jpg", "/fon.png", "/autoclicer/fon.jpg", "/autoclicer/fon.png"};
        java.net.URL imgUrl = null;
        for (String path : resourcePaths) {
            imgUrl = Autoclicer.class.getResource(path);
            if (imgUrl != null) break;
        }

        Image tempImage = null;
        if (imgUrl != null) {
            tempImage = new ImageIcon(imgUrl).getImage();
        } else {
            String[] diskPaths = {"fon.jpg", "fon.png", "src/fon.jpg", "src/fon.png", "resources/fon.jpg", "resources/fon.png"};
            for (String p : diskPaths) {
                if (new File(p).exists()) {
                    tempImage = new ImageIcon(p).getImage();
                    break;
                }
            }
        }

        if (tempImage == null) {
            System.out.println("Картинка фона не найдена! Проверьте имя файла (fon.jpg или fon.png).");
        }

        final Image bgImage = tempImage;

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight() + 50, this);
                } else {
                    g.setColor(new Color(15, 20, 15));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
                // Устанавливаем панель с фоном в окно и задаем расположение элементов
        window1.setContentPane(backgroundPanel);
        backgroundPanel.setLayout(new java.awt.BorderLayout(15, 15));


        
        //новое окно
        JButton startProc = new JButton("Start process");

        JFrame window2=new JFrame();
        window2.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window2.setSize(600,600);
        window2.getContentPane().setLayout(new BoxLayout(window2.getContentPane(), BoxLayout.Y_AXIS));
        //text
        JLabel instr2 = new JLabel("Сделай свой процесс");
        JLabel opiccol2 = new JLabel("Количество кликов");
        JLabel opicname2 = new JLabel("Name");
        JLabel opictype2 = new JLabel("Тип");
        JLabel opicdel2 = new JLabel("Задержка в ms(перед первым кликом)");
        JLabel opicstart2 = new JLabel("Нажмите когда будете готовы");
        
        //кнопки ввода
        JTextField inputCol = new JTextField("10"); // "10" - текст по умолчанию
        JTextField inputname = new JTextField("10");
         
        String[] typesArray = {
        "right","left","midle","W","A","S","D"
        };
        JComboBox<String> typeBox = new JComboBox<>(typesArray);
        
        

        //delay
        JTextField inputdelay2 = new JTextField("10"); // "10" - текст по умолчанию
        JLabel delayder2 = new JLabel("Введите сколько удерживать");
        JLabel predpreddely2 = new JLabel("Введите задержку между кликами");
        JButton startBtn = new JButton("Создать");
        JTextField inputdelayrelax2 = new JTextField("10");
        JTextField inputdelayder2 = new JTextField("10");
        
        

        //
        window2.add(instr2);
        window2.add(opicname2);
        window2.add(inputname);
        window2.add(opiccol2);
        window2.add(inputCol);

        window2.add(predpreddely2);
        window2.add(inputdelayrelax2);
         window2.add(delayder2);
        window2.add(inputdelayder2);
        window2.add(opicdel2);
        window2.add(inputdelay2);
        window2.add(opictype2); 
        window2.add(typeBox);
        window2.add(opicstart2); 
        window2.add(startBtn);
        window2.add(Box.createVerticalStrut(20)); 
        // Действие при нажатии на "Старт"
        startBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                try {
                    prost prost = new prost();
                    // Убираем пробелы и заменяем ";" на "_" чтобы не сломать файл сохранения
                    String name = inputname.getText().trim().replace(";", "_");
                    if (name.isEmpty()) {
                        javax.swing.JOptionPane.showMessageDialog(window2, "Введите имя процесса!");
                        return;
                    }

                    // .trim() убирает случайные пробелы по краям чисел
                    int count = Integer.parseInt(inputCol.getText().trim());
                    int delay = Integer.parseInt(inputdelay2.getText().trim());
                    int relax = Integer.parseInt(inputdelayrelax2.getText().trim());
                    int timeder = Integer.parseInt(inputdelayder2.getText().trim());
                    int selectedType = prost.perevod((String) typeBox.getSelectedItem());

                    Procesclic a = new Procesclic(delay, count, selectedType, name, timeder, relax);
                    saveProcess(a);
                    updateTables();
                    window2.setVisible(false);
                } catch (NumberFormatException ex) {
                    javax.swing.JOptionPane.showMessageDialog(window2, "Ошибка! В полях количества и задержек должны быть только целые числа.");
                }
            }
        });

                
            
        



        //nwe
        JButton button1= new JButton();
        button1.setText("New Process");
        JLabel nazv = new JLabel("MaxClicker");
        //
        JButton nwekButton= new JButton();
        nwekButton.setText("New Command");
        
        
        
        //nwe Comand
         JFrame window3=new JFrame();
        window3.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window3.setSize(600,600);
        window3.getContentPane().setLayout(new BoxLayout(window3.getContentPane(), BoxLayout.Y_AXIS));
        //text
        JLabel instr3 = new JLabel("Сделай свою команду");
        JLabel opiccol3 = new JLabel("Количество Processov");
        JLabel opicname3 = new JLabel("Name");
        
        //кнопки ввода
        JTextField inputCol3 = new JTextField("10"); // "10" - текст по умолчанию
        JTextField inputname3 = new JTextField("10");
         
        
        

        //delay
        
        
        
        // 3. Кнопка "Старт" на втором окне
        JButton CreateCom3 = new JButton("Создать");
        
        

        //
        window3.add(instr3);
        window3.add(opicname3);
        window3.add(inputname3);
        window3.add(opiccol3);
        window3.add(inputCol3);
        
        window3.add(opicstart2); 
        window3.add(CreateCom3);
        window3.add(Box.createVerticalStrut(20));
        
        ActionListener newcomad3 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
                int col=Integer.parseInt(inputCol3.getText());;
                String name = inputname3.getText();
                Comand a= new Comand(col,name);
                saveComand(a);
                updateTables();
                window3.setVisible(false);
            
            }
            
            
        };
        //edit comand
        JComboBox<String> nameBoxCom4 = new JComboBox<>();
        nameBoxCom4.setMaximumRowCount(10);
        JComboBox<String> nameBox4 = new JComboBox<>();
        nameBox4.setMaximumRowCount(10);
        JLabel instr4 = new JLabel("Редактируй свою команду");
        JLabel predstar4 = new JLabel("Нажми когда будешь готов");
        JLabel prednom = new JLabel("Какой это будут элемент начиная с 1");
        JLabel prednamepr = new JLabel("Какой процесс ты поставишь на это место");
        JLabel prednameCom = new JLabel("В какую команду ты это поставишь");

        JTextField inputNomer4 = new JTextField("10");
        JButton edit = new JButton("Edit Command");
        JButton edit4 = new JButton("Save");
        JFrame window4=new JFrame();
        window4.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window4.setSize(600,600);
        window4.getContentPane().setLayout(new BoxLayout(window4.getContentPane(), BoxLayout.Y_AXIS));
        
        window4.add(instr4);
        window4.add(prednamepr);
        window4.add(nameBox4);
        window4.add(prednom);
        window4.add(inputNomer4);
        window4.add(Box.createVerticalStrut(20));
        window4.add(prednameCom);
        window4.add(nameBoxCom4);
        window4.add(Box.createVerticalStrut(20));
        window4.add(predstar4);
        window4.add(edit4);
        window4.add(Box.createVerticalStrut(20));
        
        ActionListener editcomand = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String name = (String) nameBox4.getSelectedItem();
                String namek = (String) nameBoxCom4.getSelectedItem();
                if (name == null || namek == null) {
                    javax.swing.JOptionPane.showMessageDialog(window4, "Сначала создайте хотя бы один процесс и одну команду!");
                    return;
                }

                int nomer = Integer.parseInt(inputNomer4.getText().trim());
                Comand targetCom = Comand.poiskponazv(namek);

                // Проверяем, что номер попадает в размер команды (от 1 до colpr)
                if (nomer < 1 || nomer > targetCom.colpr) {
                    javax.swing.JOptionPane.showMessageDialog(window4, 
                        "Ошибка! В этой команде всего шагов: " + targetCom.colpr + ". Введите число от 1 до " + targetCom.colpr);
                    return;
                }

                targetCom.set(nomer - 1, Procesclic.getlink(name));
                rewriteComand();
                updateTables();
                window4.setVisible(false);
            } catch (NumberFormatException ex) {
                javax.swing.JOptionPane.showMessageDialog(window4, "Введите корректное число в поле номера шага!");
            }
        }
    };
        ActionListener actionedit4 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            // 1. Очищаем старые пункты
            nameBox4.removeAllItems();
            nameBoxCom4.removeAllItems();

        // 2. Заполняем актуальными процессами
            for (int i = 0; i < Procesclic.list.size(); i++) {
                nameBox4.addItem(Procesclic.getnomproces(i).name);
            }

        // 3. Заполняем актуальными командами
            for (int i = 0; i < Comand.listcolCom.size(); i++) {
                nameBoxCom4.addItem(Comand.getnomComand(i).name);
            }

            window4.setVisible(true);
            
            

            }
            
            
            
        };
//start process
        JFrame window5=new JFrame("Start Process");
        window5.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window5.setSize(600,600);
        window5.getContentPane().setLayout(new BoxLayout(window5.getContentPane(), BoxLayout.Y_AXIS));
        JButton startprocess = new JButton("RUN");




        JComboBox spisok5 =new JComboBox<String>();
        ActionListener runProcess1 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            // 1. Очищаем старые пункты
            spisok5.removeAllItems();
            

        // 2. Заполняем актуальными процессами
            for (int i = 0; i < Procesclic.list.size(); i++) {
                spisok5.addItem(Procesclic.getnomproces(i).name);
            }

        
            
            window5.setVisible(true);
        }
        };
        ActionListener runProcess5 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            String a=(String)spisok5.getSelectedItem();
            Comand.resetStop();
            new Thread(Procesclic.getlink(a)).start();
           window5.setVisible(false);
        }
        };
        window5.add(spisok5);
        startprocess.addActionListener(runProcess5);
        window5.add(startprocess);




        //6 window
        JFrame window6=new JFrame("Delete Process");
        window6.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window6.setSize(600,600);
        window6.getContentPane().setLayout(new BoxLayout(window6.getContentPane(), BoxLayout.Y_AXIS));
        JButton delprocess6 = new JButton("DELETE");
        JButton deleteprocess1 = new JButton("Delete Process");
        JLabel opic6 = new JLabel("Что вы хотите удалить?");


        JComboBox spisok6 =new JComboBox<String>();
        ActionListener delProcess1 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            // 1. Очищаем старые пункты
            spisok6.removeAllItems();
            

        // 2. Заполняем актуальными процессами
            for (int i = 0; i < Procesclic.list.size(); i++) {
                spisok6.addItem(Procesclic.getnomproces(i).name);
            }

            window6.setVisible(true);
        }
        };
        ActionListener deleteProcess6 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            String a=(String)spisok6.getSelectedItem();
            Procesclic.deleteProcess(Procesclic.getlink(a));
            rewriteAllProcesses();
            updateTables();
            window6.setVisible(false);
        }
        };
        delprocess6.addActionListener(deleteProcess6);
        deleteprocess1.addActionListener(delProcess1);
        window6.add(opic6);
        window6.add(spisok6);
        window6.add(Box.createVerticalStrut(400));
        window6.add(delprocess6);
        //windowdelCom

        JFrame window7=new JFrame("Delete Command");
        window7.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window7.setSize(600,600);
        window7.getContentPane().setLayout(new BoxLayout(window7.getContentPane(), BoxLayout.Y_AXIS));
        JButton delcom7 = new JButton("DELETE");
        JButton deletecomand1 = new JButton("Delete Command");
        JLabel opic7 = new JLabel("Что вы хотите удалить?");


        JComboBox spisok7 =new JComboBox<String>();
        ActionListener delComand1 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            // 1. Очищаем старые пункты
            spisok7.removeAllItems();
            

        // 2. Заполняем актуальными процессами
            for (int i = 0; i < Comand.listcolCom.size(); i++) {
                spisok7.addItem(Comand.getnomComand(i).name);
            }

            window7.setVisible(true);
        }
        };
        ActionListener deleteComand7 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            String a=(String)spisok7.getSelectedItem();
            Comand.deleteComand(a);
            rewriteComand();
            updateTables();
            window7.setVisible(false);
        }
        };
        delcom7.addActionListener(deleteComand7);
        deletecomand1.addActionListener(delComand1);
        window7.add(opic7);
        window7.add(spisok7);
        window7.add(Box.createVerticalStrut(400));
        window7.add(delcom7);


        //window8
        

        JFrame window8=new JFrame("Run Comand");
        window8.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window8.setSize(600,600);
        window8.getContentPane().setLayout(new BoxLayout(window8.getContentPane(), BoxLayout.Y_AXIS));
        JButton runcom8 = new JButton("Run comand");
        JButton runcomand1 = new JButton("Run Comand");
        JLabel opic8 = new JLabel("Какую команду вы хотите запустить");
        JTextField inputonce8 = new JTextField("10");
        JLabel opicnum8 = new JLabel("Сколько раз сработает?");
        JComboBox spisok8 =new JComboBox<String>();
        ActionListener runComand1 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            // 1. Очищаем старые пункты
            spisok8.removeAllItems();
            

        // 2. Заполняем актуальными процессами
            for (int i = 0; i < Comand.listcolCom.size(); i++) {
                spisok8.addItem(Comand.getnomComand(i).name);
            }

            window8.setVisible(true);
        }
        };
        ActionListener runComand8 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            String a=(String)spisok8.getSelectedItem();
            int b=Integer.parseInt(inputonce8.getText());;
            Comand.resetStop();
            Comand.poiskponazv(a).setonce(b);
            new Thread(Comand.poiskponazv(a)).start();
            window8.setVisible(false);
        }
        };
        runcom8.addActionListener(runComand8);
        runcomand1.addActionListener(runComand1);
        window8.add(opic8);
        window8.add(spisok8);
        window8.add(opicnum8);
        window8.add(inputonce8);
        window8.add(Box.createVerticalStrut(400));
        window8.add(runcom8);
        //кнопка обновления
                // 1. Создаём кнопку (изначально скрыта)
        JButton updateBtn = new JButton("Обновить");
        updateBtn.setVisible(false);
        updateBtn.setBackground(new Color(0, 180, 60)); // Зелёный цвет
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFont(new Font("Arial", Font.BOLD, 15));

        // 2. По нажатию — обновляем и перезапускаем сразу
        updateBtn.addActionListener(e -> Updater.installUpdate(true));

        // 3. Добавляем кнопку в центр верхней панели (между левыми и правыми кнопками)
        JPanel topCenter = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        topCenter.setOpaque(false);
        topCenter.add(updateBtn);
        

        // 4. Запускаем фоновую проверку (передаём ей кнопку)
        Updater.checkAndDownload(updateBtn);

        // 5. Если пользователь не нажал кнопку — всё равно обновим при закрытии окна
        window1.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                Updater.installUpdate(false);
            }
        });



        //window9
        

        JFrame window9=new JFrame("Set Process");
        window9.setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        window9.setSize(600,600);
        window9.getContentPane().setLayout(new BoxLayout(window9.getContentPane(), BoxLayout.Y_AXIS));
        JButton Createcom9 = new JButton("Set mouse");
        JButton setmouseprocess1 = new JButton("Set mouse");
        JLabel opic9 = new JLabel("Куда вы хотите переместить мышку?");
        JTextField inputname9 = new JTextField("10");
        JTextField inputx9 = new JTextField("10");
        JTextField inputy9 = new JTextField("10");
        JLabel opicx9 = new JLabel("Координата x");
        JLabel opicy9 = new JLabel("Координата y");
        JLabel opicname9 = new JLabel("Имя");
        ActionListener setmProcess1 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            // 1. Очищаем старые пункты
            

            window9.setVisible(true);
        }
        };
        ActionListener setmouse9 = new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) { 
            int x=Integer.parseInt(inputx9.getText());;
            int y=Integer.parseInt(inputy9.getText());;
            String a= inputname9.getText();
            Comand.resetStop();
            Procesclic p = new Procesclic(x, y, a);
            saveProcess(p);
            updateTables();
            window9.setVisible(false);
        }
        };
        Createcom9.addActionListener(setmouse9);
        setmouseprocess1.addActionListener(setmProcess1);
        
        window9.add(opic9);
        window9.add(opicname9);
        window9.add(inputname9);
        window9.add(opicx9);
        window9.add(inputx9);
        window9.add(opicy9);
        window9.add(inputy9);
        window9.add(Box.createVerticalStrut(400));
        window9.add(Createcom9);

       edit.addActionListener(actionedit4);
        CreateCom3.addActionListener(newcomad3);
        edit4.addActionListener(editcomand);
        button1.addActionListener(e -> window2.setVisible(true));
        nwekButton.addActionListener(e -> window3.setVisible(true));
        startProc.addActionListener(runProcess1);



           // --- СОЗДАНИЕ ТРЁХ ТАБЛИЦ В ЦЕНТРЕ ОКНА ---
        
        // 1. Таблица кликов и клавиш (без столбца координат)
        String[] procColumns = {"Имя", "Действие", "Кликов", "Задержка до", "Удержание", "Между кликами"};
        procTableModel = new DefaultTableModel(procColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable procTable = new JTable(procTableModel);
        procTable.setFont(new Font("Arial", Font.PLAIN, 14));
        procTable.setRowHeight(25);
        procTable.setBackground(new Color(20, 25, 20));
        procTable.setForeground(new Color(0, 255, 70));
        procTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        // 2. Отдельная таблица для перемещений мыши
        String[] mouseColumns = {"Имя точки", "Координата X", "Координата Y"};
        mouseTableModel = new DefaultTableModel(mouseColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable mouseTable = new JTable(mouseTableModel);
        mouseTable.setFont(new Font("Arial", Font.PLAIN, 14));
        mouseTable.setRowHeight(25);
        mouseTable.setBackground(new Color(20, 25, 20));
        mouseTable.setForeground(new Color(0, 255, 70));
        mouseTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        // 3. Таблица команд
        String[] comColumns = {"Имя команды", "Шагов", "Последовательность процессов"};
        comTableModel = new DefaultTableModel(comColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable comTable = new JTable(comTableModel);
        comTable.setFont(new Font("Arial", Font.PLAIN, 14));
        comTable.setBackground(new Color(20, 25, 20));
        comTable.setForeground(new Color(0, 255, 70));
        comTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        // Настраиваем ширину столбцов (первые два узкие, третий — широкий на всё оставшееся место)
        comTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        comTable.getColumnModel().getColumn(0).setMaxWidth(250);
        comTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        comTable.getColumnModel().getColumn(1).setMaxWidth(90);

        // Включаем перенос строк (JTextArea) для 3-го столбца и автоподбор высоты строки
        comTable.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.TableCellRenderer() {
            private final javax.swing.JTextArea textArea = new javax.swing.JTextArea();

            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                textArea.setText(value != null ? value.toString() : "");
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                textArea.setFont(table.getFont());
                textArea.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                textArea.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());

                // Вычисляем нужную высоту строки под количество перенесённых строчек
                int colWidth = table.getColumnModel().getColumn(column).getWidth();
                if (colWidth > 0) {
                    textArea.setSize(colWidth, Short.MAX_VALUE);
                    int preferredHeight = textArea.getPreferredSize().height + 8;
                    if (table.getRowHeight(row) != preferredHeight) {
                        table.setRowHeight(row, Math.max(28, preferredHeight));
                    }
                }
                return textArea;
            }
        });

        // Оборачиваем каждую таблицу в JScrollPane (чтобы работала прокрутка и виднелись заголовки столбцов)
        JScrollPane procScroll = new JScrollPane(procTable);
        procScroll.getViewport().setBackground(new Color(15, 20, 15));

        JScrollPane mouseScroll = new JScrollPane(mouseTable);
        mouseScroll.getViewport().setBackground(new Color(15, 20, 15));

        JScrollPane comScroll = new JScrollPane(comTable);
        comScroll.getViewport().setBackground(new Color(15, 20, 15));

        // Создаём панель вкладок для переключения между процессами, мышкой и командами
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 15));
        tabbedPane.addTab("Клики и клавиши (Processes)", procScroll);
        tabbedPane.addTab("Мышка (Mouse Move)", mouseScroll);
        tabbedPane.addTab("Команды (Commands)", comScroll);

        // Добавляем вкладки в центр главного окна
        window1.add(tabbedPane, java.awt.BorderLayout.CENTER);


        // Первичное заполнение таблиц при запуске
        updateTables();
        
         // 1. Верхняя панель: слева — название и New Process, справа — New Command и Edit Command
        JPanel topPanel = new JPanel(new java.awt.BorderLayout());
        topPanel.setOpaque(false);

        JPanel topLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topLeft.setOpaque(false);
        topLeft.add(setmouseprocess1);
        topLeft.add(button1);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        topRight.setOpaque(false);
        topRight.add(nwekButton);
        topRight.add(edit);

        

        // 2. Нижняя панель: слева — Start Process и Delete Process, справа — Delete Comand
        JPanel bottomPanel = new JPanel(new java.awt.BorderLayout());
        bottomPanel.setOpaque(false);

        JPanel bottomLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bottomLeft.setOpaque(false);
        bottomLeft.add(startProc);
        bottomLeft.add(runcomand1);
        

        JPanel bottomRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomRight.setOpaque(false);
        bottomRight.add(deletecomand1);
        bottomRight.add(deleteprocess1);

        bottomPanel.add(bottomLeft, java.awt.BorderLayout.WEST);
        bottomPanel.add(bottomRight, java.awt.BorderLayout.EAST);
        topPanel.add(topLeft, java.awt.BorderLayout.WEST);
        topPanel.add(topRight, java.awt.BorderLayout.EAST);
        topPanel.add(topCenter, java.awt.BorderLayout.CENTER);
        // Добавляем верх и низ в главное окно
        window1.add(topPanel, java.awt.BorderLayout.NORTH);
        window1.add(bottomPanel, java.awt.BorderLayout.SOUTH);
        // Настраиваем единый крупный размер и шрифт для всех кнопок главного окна
        Dimension btnSize = new Dimension(200, 60); // Ширина 200px, высота 60px
        Font btnFont = new Font("Arial", Font.BOLD, 16); // Крупный жирный шрифт

        JButton[] mainButtons = {
            setmouseprocess1, button1, nwekButton, edit, 
            startProc, runcomand1, deletecomand1, deleteprocess1
        };

        for (JButton btn : mainButtons) {
            btn.setPreferredSize(btnSize);
            btn.setFont(btnFont);
        }

        window1.setVisible(true);

    }
    
}
