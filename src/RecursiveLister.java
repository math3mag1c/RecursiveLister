import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

public class RecursiveLister extends JFrame {
    private JTextArea displayArea;
    private JScrollPane scrollPane;
    private JButton startBtn;
    private JButton quitBtn;
    private JLabel titleLabel;

    public RecursiveLister() {
        setTitle("Recursive File Searcher");
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        titleLabel = new JLabel("Recursive Directory Lister", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));

        displayArea = new JTextArea(20, 50);
        displayArea.setEditable(false);
        scrollPane = new JScrollPane(displayArea);

        JPanel buttonPanel = new JPanel();
        startBtn = new JButton("Start");
        quitBtn = new JButton("Quit");
        buttonPanel.add(startBtn);
        buttonPanel.add(quitBtn);

        add(titleLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        startBtn.addActionListener(e -> startFileDiscovery());

        quitBtn.addActionListener(e -> System.exit(0));

        pack();
        this.setVisible(true);
        setLocationRelativeTo(null);
    }

    private void startFileDiscovery() {
        JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir")));
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedDir = chooser.getSelectedFile();
            displayArea.setText("");

            new SwingWorker<Void, String>() {
                @Override
                protected Void doInBackground() {
                    scanRecursive(selectedDir);
                    return null;
                }

                private void scanRecursive(File file) {
                    if (file.isDirectory()) {
                        File[] files = file.listFiles();
                        if (files != null) {
                            for (File f : files) scanRecursive(f);
                        }
                    } else {
                        publish(file.getAbsolutePath());
                    }
                }

                @Override
                protected void process(List<String> chunks) {
                    for (String path : chunks) {
                        displayArea.append(path + "\n");
                    }
                }
            }.execute();
        }
    }

    public static void main(String[] args) {
        new RecursiveLister();
    }
}