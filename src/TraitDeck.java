import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class TraitDeck {
    record Trait(String name, String group) {
        boolean fits(Trait t) { return group.isEmpty() || !group.equals(t.group); }
    }
    static final Trait[] traits = {
        new Trait("Alien DNA",""), new Trait("Dream Home",""),
        new Trait("Empath",""), new Trait("Extrovert","Social"),
        new Trait("Freestar Collective Settler","Faction"), new Trait("Hero Worshipped",""),
        new Trait("Introvert","Social"), new Trait("Kid Stuff",""),
        new Trait("Neon Street Rat","Faction"), new Trait("Raised Enlightened","Faith"),
        new Trait("Raised Universal","Faith"), new Trait("Serpent's Embrace","Faith"),
        new Trait("Spaced","Habitat"), new Trait("Taskmaster",""),
        new Trait("Terra Firma","Habitat"), new Trait("United Colonies Native","Faction"),
        new Trait("Wanted","")
    };
    final Stack<List<Trait>> deck = new Stack<>(), history = new Stack<>();
    List<Trait> current = List.of();

    void roll() {
        if (deck.empty()) {
            // Each unordered compatible triple appears exactly once.
            for(int i=0;i<traits.length;i++)
                for(int j=i+1;j<traits.length;j++)
                    for(int k=j+1;k<traits.length;k++) {
                        Trait a=traits[i], b=traits[j], c=traits[k];
                        if(a.fits(b) && a.fits(c) && b.fits(c)) deck.push(List.of(a,b,c));
                    }
            do Collections.shuffle(deck); while(deck.peek().equals(current));
        }
        if(!current.isEmpty()) history.push(current);
        current=deck.pop();
    }
    void undo() { if(!history.empty()) current=history.pop(); }

    static final Color navy=new Color(0x071426), panel=new Color(0x10243B),
        line=new Color(0x31506B), ice=new Color(0xEDF6FF), muted=new Color(0xA3BCD2),
        cyan=new Color(0x83E3FC), gold=new Color(0xFFCA70);
    static JLabel label(String s,int size,Color color) {
        JLabel l=new JLabel(s);
        l.setFont(new Font("Segoe UI",Font.BOLD,size));
        l.setForeground(color);
        return l;
    }
    static JPanel box(int gap) {
        JPanel p=new JPanel(new BorderLayout(gap,gap));
        p.setOpaque(false);
        return p;
    }
    static JButton button(String name,boolean primary) {
        JButton b=new JButton(name) {
            protected void paintComponent(Graphics g) {
                int w=getWidth()-1,h=getHeight()-1;
                Polygon path=new Polygon(new int[]{10,w,w,w-10,0,0},new int[]{0,0,h-10,h,h,10},6);
                boolean lit=isEnabled() && (getModel().isRollover() || hasFocus());
                g.setColor(getModel().isPressed()?muted:lit?ice:primary?cyan:panel);
                g.fillPolygon(path);
                g.setColor(isEnabled()?cyan:line);
                g.drawPolygon(path);
                setForeground(primary||lit?navy:isEnabled()?ice:muted);
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(new Font("Consolas",Font.BOLD,16));
        b.setPreferredSize(new Dimension(135,48));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    final JList<Trait> all=new JList<>(traits), picks=new JList<>();
    final JButton back=button("UNDO",false), next=button("ROLL TRAITS   >",true);
    final JLabel count=label("",13,gold);
    JPanel listPanel(JList<Trait> list,boolean result) {
        JPanel p=box(0), head=box(0);
        p.setBorder(new LineBorder(line));
        head.setOpaque(true);
        head.setBackground(new Color(0x203C57));
        head.setBorder(new EmptyBorder(10,15,10,15));
        head.add(label(result?"YOUR TRAITS":"TRAIT CATALOG",14,ice));
        head.add(result?count:label("17",14,cyan),"East");
        p.add(head,"North");
        list.setBackground(panel);
        list.setFixedCellHeight(result?68:29);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer((view,t,index,selected,focus)->{
            boolean active=result||current.contains(t);
            JPanel row=box(12);
            row.setOpaque(true);
            row.setBackground(selected?new Color(0x285471):active?new Color(0x173951):index%2==0?panel:new Color(0x0D2036));
            row.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0,active?3:0,result?2:0,0,active?cyan:line),
                new EmptyBorder(0,active?12:15,0,14)));
            JLabel number=label("%02d".formatted(index+1),result?19:12,active?cyan:muted);
            row.add(number,"West");
            row.add(label(t.name,result?19:15,active?ice:muted));
            if(!result) row.add(label(t.group,12,muted),"East");
            return row;
        });
        JScrollPane scroll=new JScrollPane(list);
        scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(380,result?204:493));
        p.add(scroll);
        return p;
    }
    void refresh() {
        picks.setListData(current.toArray(Trait[]::new));
        all.clearSelection();
        all.repaint();
        back.setEnabled(!history.empty());
        count.setText("03 / 03");
    }
    void show() {
        JFrame frame=new JFrame("Starfield  |  Trait Generator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root=box(20), header=box(3), body=box(0), right=box(16);
        root.setBorder(new EmptyBorder(22,26,26,26));
        root.setOpaque(true);
        root.setBackground(navy);
        header.add(label("S T A R F I E L D     /     NEW GAME   +   NG+",13,cyan),"North");
        header.add(label("Trait Generator",32,ice));
        root.add(header,"North");
        body.setLayout(new GridLayout(1,2,22,0));
        body.add(listPanel(all,false));
        right.add(listPanel(picks,true),"North");
        JPanel orbit=new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D d=(Graphics2D)g.create();
                d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Random r=new Random(17);
                for(int i=0;i<95;i++){
                    d.setColor(i%7==0?muted:line);
                    d.fillRect(r.nextInt(getWidth()),r.nextInt(getHeight()),2,2);
                }
                d.translate(getWidth()/2,getHeight()/2);
                double scale=Math.min(getWidth()/365.,getHeight()/175.);
                d.scale(scale,scale);
                d.rotate(-.32);
                d.setColor(line);
                for(int a=85;a<=165;a+=40) d.drawOval(-a,-a/3,2*a,2*(a/3));
                d.setPaint(new GradientPaint(-38,-40,cyan,25,26,panel));
                d.fillOval(-53,-53,106,106);
                d.setColor(cyan);
                d.drawArc(-85,-28,170,56,180,180);
                d.setColor(gold);
                d.fillOval(119,-6,12,12);
                d.dispose();
            }
        };
        right.add(orbit);
        JPanel controls=box(12), buttons=box(10);
        controls.add(label("Three compatible traits per roll",14,muted),"North");
        buttons.add(back,"West");
        buttons.add(next);
        controls.add(buttons);
        right.add(controls,"South");
        body.add(right);
        root.add(body);
        next.addActionListener(e->{roll();refresh();});
        back.addActionListener(e->{undo();refresh();});
        roll();
        refresh();
        frame.setContentPane(root);
        frame.getRootPane().setDefaultButton(next);
        frame.pack();
        frame.setMinimumSize(new Dimension(880,600));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->new TraitDeck().show());
    }
}
