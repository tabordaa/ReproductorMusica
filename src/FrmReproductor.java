import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.WindowConstants;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import com.fasterxml.jackson.databind.ObjectMapper;

import entidades.Artista;
import entidades.Artistas;
import entidades.Cancion;

public class FrmReproductor extends JFrame {

    private JTree arbol;
    DefaultMutableTreeNode nodoRaiz;
    JLabel lblFoto;
    JPanel pnlFoto, pnlLetra;
    JTextArea txtLetra;

    public FrmReproductor() {
        setSize(600, 400);
        setTitle("Mi música");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JToolBar tbArtista = new JToolBar();

        JButton btnReproducir = new JButton();
        btnReproducir.setIcon(new ImageIcon(getClass().getResource("/iconos/Reproducir.png")));
        btnReproducir.setToolTipText("Reproducir");
        btnReproducir.addActionListener(evt -> {
            btnReproducir();
        });
        tbArtista.add(btnReproducir);

        // Crear el nodo raíz del árbol
        nodoRaiz = new DefaultMutableTreeNode("Artistas");

        // Crear el modelo del árbol
        arbol = new JTree(new DefaultTreeModel(nodoRaiz));
        JScrollPane spArbol = new JScrollPane(arbol);

        // Agregar listener para detectar selección de nodos
        arbol.addTreeSelectionListener(new TreeSelectionListener() {
            @Override
            public void valueChanged(TreeSelectionEvent e) {
                mostrarFoto();
                mostrarLetra();
            }
        });

        // Componentes para despliegue de foto y letra
        pnlFoto = new JPanel();
        pnlLetra = new JPanel(new BorderLayout());

        lblFoto = new JLabel();
        JScrollPane spFoto = new JScrollPane(lblFoto);

        pnlFoto.add(spFoto);

        txtLetra = new JTextArea();
        txtLetra.setEditable(false); // Evita que el usuario edite la letra
        txtLetra.setLineWrap(true);
        txtLetra.setWrapStyleWord(true);

        JScrollPane spLetra = new JScrollPane(txtLetra);
        pnlLetra.add(spLetra, BorderLayout.CENTER);

        JTabbedPane tpDatos = new JTabbedPane();

        tpDatos.addTab("Foto", pnlFoto);
        tpDatos.addTab("Letra", pnlLetra);

        // Divisor entre el árbol y el Foto
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spArbol, tpDatos);
        splitPane.setDividerLocation(250); // Tamaño inicial del árbol

        getContentPane().add(tbArtista, BorderLayout.NORTH);
        getContentPane().add(splitPane, BorderLayout.CENTER);

    }

    private void mostrarFoto() {

    }

    private void btnReproducir() {

    }

    private void mostrarLetra() {
    }

}
