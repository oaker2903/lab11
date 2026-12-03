package it.unibo.oop.reactivegui03;

import it.unibo.oop.JFrameUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Third experiment with reactive gui.
 */
public final class AnotherConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final long SLEEP_TIME_COUNTER = 10_000L;
    private static final Logger LOGGER = LoggerFactory.getLogger(AnotherConcurrentGUI.class);
    /** Label that shows the current counter value. */
    private final JLabel display = new JLabel();

    /**
     * Builds a new CGUI.
     */
    public AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(display);
        final JButton stop = new JButton("stop");
        final JButton up = new JButton("up");
        final JButton down = new JButton("down");
        panel.add(down);
        panel.add(up);
        panel.add(stop);

        /*
         * Principal Agent
         */
        final Agent agent = new Agent();
        new Thread(agent).start();
        final Agent disableAgent = new Agent() {
            @Override
            public void run() {
                try {
                    Thread.sleep(SLEEP_TIME_COUNTER);
                } catch (final InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
                agent.stopCounting();
                up.setEnabled(false);
                down.setEnabled(false);
            }
        };
        new Thread(disableAgent).start();
        stop.addActionListener(e -> {
            agent.stopCounting();
            up.setEnabled(false);
            down.setEnabled(false);
        });
        down.addActionListener(e -> agent.decreaseCounting());
        up.addActionListener(e -> agent.increaseCounting());
        this.getContentPane().add(panel);
        this.setVisible(true);
    }

    /*
     * Private Class Agent 
     */
    private class Agent implements Runnable {

        private volatile boolean stop;
        private volatile boolean isUp = true;

        @Override
        public void run() {
            int counter = 0;
            while (!this.stop) {
                try {
                    // The EDT doesn't access `counter` anymore, it doesn't need to be volatile
                    final var nextText = Integer.toString(counter);
                    SwingUtilities.invokeAndWait(() -> AnotherConcurrentGUI.this.display.setText(nextText));
                    counter += isUp ? 1 : -1;
                    Thread.sleep(100);
                } catch (final InvocationTargetException | InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
            }
        }

        void stopCounting() {
            this.stop = true;
        }

        void decreaseCounting() {
            this.isUp = false;
        }

        void increaseCounting() {
            this.isUp = true;
        }
    }
}
