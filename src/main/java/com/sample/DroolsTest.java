package com.sample;

import org.kie.api.KieServices;
import org.kie.api.definition.type.FactType;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class DroolsTest {

    private static KieSession kSession;
    private static FactType questionType;
    private static FactType answerType;
    private static FactType recommendationType;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                KieServices ks = KieServices.Factory.get();
                KieContainer kContainer = ks.getKieClasspathContainer();
                kSession = kContainer.newKieSession("ksession-rules");

                questionType       = kSession.getKieBase().getFactType("com.sample.rules", "Question");
                answerType         = kSession.getKieBase().getFactType("com.sample.rules", "Answer");
                recommendationType = kSession.getKieBase().getFactType("com.sample.rules", "Recommendation");

                kSession.fireAllRules();

                showNextStep();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Błąd: " + e.getMessage());
            }
        });
    }

    private static void showNextStep() {
        try {
            Object question = null;
            for (Object obj : kSession.getObjects()) {
                if (questionType.getFactClass().isInstance(obj)) {
                    question = obj;
                    break;
                }
            }
            if (question != null) {
                showQuestionWindow(question);
                return;
            }

            Object recommendation = null;
            for (Object obj : kSession.getObjects()) {
                if (recommendationType.getFactClass().isInstance(obj)) {
                    recommendation = obj;
                    break;
                }
            }
            if (recommendation != null) {
                String category = (String) recommendationType.get(recommendation, "category");
                String fontName = (String) recommendationType.get(recommendation, "fontName");

                JOptionPane.showMessageDialog(null,
                        "Category: " + category + "\n" +
                        "Font name: " + fontName + "\n\n");
            } else {
                JOptionPane.showMessageDialog(null, "Koniec dialogu.");
            }
            kSession.dispose();
            System.exit(0);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Błąd: " + e.getMessage());
        }
    }

    private static void showQuestionWindow(Object question) throws Exception {
        String qid  = (String) questionType.get(question, "id");
        String text = (String) questionType.get(question, "text");
        String selectionMode = (String) questionType.get(question, "selectionMode");

        List<String> options = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Object opt = questionType.get(question, "option" + i);
            if (opt != null && !((String) opt).isEmpty()) {
                options.add((String) opt);
            }
        }

        JFrame frame = new JFrame("System regułowy - pytanie");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(500, 350);
        frame.setLayout(new BorderLayout());

        JLabel questionLabel = new JLabel(
                "<html><body style='width:400px'>" + text + "</body></html>");
        questionLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        frame.add(questionLabel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        List<JRadioButton> radioButtons = new ArrayList<>();
        List<JCheckBox>    checkBoxes    = new ArrayList<>();

        boolean multiple = "MULTI".equalsIgnoreCase(selectionMode)
                        || "MULTIPLE".equalsIgnoreCase(selectionMode);

        if (multiple) {
            for (String option : options) {
                JCheckBox cb = new JCheckBox(option);
                cb.setActionCommand(option);
                checkBoxes.add(cb);
                optionsPanel.add(cb);
            }
        } else {
            ButtonGroup group = new ButtonGroup();
            for (String option : options) {
                JRadioButton rb = new JRadioButton(option);
                rb.setActionCommand(option);
                group.add(rb);
                radioButtons.add(rb);
                optionsPanel.add(rb);
            }
            if (!radioButtons.isEmpty()) {
                radioButtons.get(0).setSelected(true);
            }
        }
        frame.add(optionsPanel, BorderLayout.CENTER);

        JButton submit = new JButton("Zatwierdź");
        submit.addActionListener(e -> {
            try {
                String selected;
                if (multiple) {
                    List<String> chosen = new ArrayList<>();
                    for (JCheckBox cb : checkBoxes) {
                        if (cb.isSelected()) chosen.add(cb.getActionCommand());
                    }
                    if (chosen.isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "Proszę wybrać co najmniej jedną odpowiedź.");
                        return;
                    }
                    selected = String.join(",", chosen);
                } else {
                    String picked = null;
                    for (JRadioButton rb : radioButtons) {
                        if (rb.isSelected()) { picked = rb.getActionCommand(); break; }
                    }
                    if (picked == null) {
                        JOptionPane.showMessageDialog(frame, "Proszę wybrać odpowiedź.");
                        return;
                    }
                    selected = picked;
                }

                kSession.delete(kSession.getFactHandle(question));

                Object answer = answerType.newInstance();
                answerType.set(answer, "questionId", qid);
                answerType.set(answer, "value", selected);
                kSession.insert(answer);

                kSession.fireAllRules();

                frame.dispose();
                showNextStep();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Błąd: " + ex.getMessage());
            }
        });
        frame.add(submit, BorderLayout.SOUTH);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                kSession.dispose();
                System.exit(0);
            }
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
