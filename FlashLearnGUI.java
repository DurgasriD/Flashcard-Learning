import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class FlashLearnGUI extends JFrame {
    private final ArrayList<Flashcard> cards = new ArrayList<>();
    private final ArrayList<Flashcard> weakCards = new ArrayList<>();
    private int totalAttempts, correctAnswers, wrongAnswers;

    private final Color navy = new Color(31, 45, 74);
    private final Color blue = new Color(55, 115, 190);
    private final Color light = new Color(242, 246, 252);

    public FlashLearnGUI() {
        setTitle("FlashLearn - Flashcard Learning System");
        setSize(850, 570);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(light);

        JLabel heading = new JLabel("FLASHLEARN", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(navy);
        heading.setBorder(BorderFactory.createEmptyBorder(24, 10, 24, 10));
        add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(3, 2, 18, 18));
        center.setBackground(light);
        center.setBorder(BorderFactory.createEmptyBorder(35, 55, 35, 55));
        addButton(center, "Add New Flashcard", e -> addCard());
        addButton(center, "All Flashcards Repository", e -> viewCards());
        addButton(center, "Interactive Study Mode", e -> studyCards());
        addButton(center, "Weak Questions List", e -> viewWeakCards());
        addButton(center, "Revision Mode", e -> revisionMode());
        addButton(center, "Student Learning Progress", e -> showProgress());
        add(center, BorderLayout.CENTER);

        JLabel footer = new JLabel("Learn • Practice • Revise • Improve", SwingConstants.CENTER);
        footer.setFont(new Font("Arial", Font.ITALIC, 15));
        footer.setForeground(navy);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 10, 18, 10));
        add(footer, BorderLayout.SOUTH);
    }

    private void addButton(JPanel panel, String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 17));
        button.setForeground(Color.WHITE);
        button.setBackground(blue);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));
        button.addActionListener(action);
        panel.add(button);
    }

    // 1. Add New Flashcard
    private void addCard() {
        JTextField question = new JTextField(25);
        JTextField answer = new JTextField(25);
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 12));
        form.add(new JLabel("Question:"));
        form.add(question);
        form.add(new JLabel("Answer:"));
        form.add(answer);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Flashcard",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String q = question.getText().trim();
            String a = answer.getText().trim();
            if (q.isEmpty() || a.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Question and answer cannot be empty.",
                        "Input Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cards.add(new Flashcard(q, a));
            JOptionPane.showMessageDialog(this, "Flashcard added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // 2. All Flashcards Repository
    private void viewCards() {
        if (cards.isEmpty()) {
            message("No flashcards available. Add a flashcard first.");
            return;
        }
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"S.No.", "Question", "Answer"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (int i = 0; i < cards.size(); i++) {
            Flashcard c = cards.get(i);
            model.addRow(new Object[]{i + 1, c.question, c.answer});
        }
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        JScrollPane pane = new JScrollPane(table);
        pane.setPreferredSize(new Dimension(720, 300));
        JOptionPane.showMessageDialog(this, pane, "All Flashcards Repository",
                JOptionPane.PLAIN_MESSAGE);
    }

    // 3. Interactive Study Mode
    private void studyCards() {
        if (cards.isEmpty()) {
            message("Add flashcards first.");
            return;
        }
        int sessionCorrect = 0;
        for (Flashcard card : new ArrayList<>(cards)) {
            String answer = JOptionPane.showInputDialog(this, card.question,
                    "Interactive Study Mode", JOptionPane.QUESTION_MESSAGE);
            if (answer == null) break;
            totalAttempts++;
            if (answer.trim().equalsIgnoreCase(card.answer)) {
                correctAnswers++;
                sessionCorrect++;
                weakCards.remove(card);
                JOptionPane.showMessageDialog(this, "Correct answer!", "Study Result",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                wrongAnswers++;
                if (!weakCards.contains(card)) weakCards.add(card);
                JOptionPane.showMessageDialog(this, "Incorrect answer.\nCorrect answer: "
                        + card.answer, "Study Result", JOptionPane.WARNING_MESSAGE);
            }
        }
        JOptionPane.showMessageDialog(this, "Study session completed.\nCorrect answers: "
                + sessionCorrect, "Study Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    // 4. Weak Questions List
    private void viewWeakCards() {
        if (weakCards.isEmpty()) {
            message("No weak questions. Great progress!");
            return;
        }
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"S.No.", "Weak Question"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (int i = 0; i < weakCards.size(); i++)
            model.addRow(new Object[]{i + 1, weakCards.get(i).question});

        JTable table = new JTable(model);
        table.setRowHeight(28);
        JScrollPane pane = new JScrollPane(table);
        pane.setPreferredSize(new Dimension(650, 280));
        JOptionPane.showMessageDialog(this, pane, "Weak Questions List",
                JOptionPane.PLAIN_MESSAGE);
    }

    // 5. Revision Mode
    private void revisionMode() {
        if (weakCards.isEmpty()) {
            message("No weak questions available for revision.");
            return;
        }
        int revised = 0;
        for (Flashcard card : new ArrayList<>(weakCards)) {
            String answer = JOptionPane.showInputDialog(this, card.question,
                    "Revision Mode", JOptionPane.QUESTION_MESSAGE);
            if (answer == null) break;
            totalAttempts++;
            revised++;
            if (answer.trim().equalsIgnoreCase(card.answer)) {
                correctAnswers++;
                weakCards.remove(card);
                JOptionPane.showMessageDialog(this,
                        "Correct! Question mastered and removed from weak list.",
                        "Revision Result", JOptionPane.INFORMATION_MESSAGE);
            } else {
                wrongAnswers++;
                JOptionPane.showMessageDialog(this, "Keep practicing!\nCorrect answer: "
                        + card.answer, "Revision Result", JOptionPane.WARNING_MESSAGE);
            }
        }
        JOptionPane.showMessageDialog(this, "Revision completed.\nQuestions attempted: "
                + revised + "\nRemaining weak questions: " + weakCards.size(),
                "Revision Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    // 6. Student Learning Progress
    private void showProgress() {
        double accuracy = totalAttempts == 0 ? 0
                : correctAnswers * 100.0 / totalAttempts;
        String html = String.format(
                "<html><div style='font-family:Arial; width:330px;'>"
                + "<h2 style='color:#1f2d4a;'>Learning Progress</h2>"
                + "<p>Total Flashcards: <b>%d</b></p>"
                + "<p>Total Attempts: <b>%d</b></p>"
                + "<p>Correct Answers: <b>%d</b></p>"
                + "<p>Wrong Answers: <b>%d</b></p>"
                + "<p>Weak Questions: <b>%d</b></p>"
                + "<h3 style='color:#3773be;'>Accuracy: %.2f%%</h3></div></html>",
                cards.size(), totalAttempts, correctAnswers, wrongAnswers,
                weakCards.size(), accuracy);
        JOptionPane.showMessageDialog(this, html, "Student Learning Progress",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "FlashLearn",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static class Flashcard {
        String question, answer;
        Flashcard(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FlashLearnGUI().setVisible(true));
    }
}
