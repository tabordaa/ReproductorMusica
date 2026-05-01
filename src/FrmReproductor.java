import java.awt.BorderLayout;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;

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
import javax.swing.SwingConstants;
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
        setSize(800, 500);
        setTitle("Mi música");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JToolBar tbArtista = new JToolBar();

        JButton btnReproducir = new JButton();
        btnReproducir.setIcon(new ImageIcon(getClass().getResource("/iconos/Reproducir.png")));
        btnReproducir.setToolTipText("Reproducir");
        btnReproducir.addActionListener(evt -> {
            btnReproducir();
        });
        tbArtista.add(btnReproducir);

        // Botón para pausar/reanudar la reproducción
        JButton btnPausar = new JButton("⏸ Pausar");
        btnPausar.setToolTipText("Pausar / Reanudar reproducción");
        btnPausar.addActionListener(evt -> {
            boolean quedoPausado = ReproductorAudio.togglePausa();
            if (quedoPausado) {
                btnPausar.setText("▶ Reanudar");
                btnPausar.setToolTipText("Reanudar reproducción");
            } else {
                btnPausar.setText("⏸ Pausar");
                btnPausar.setToolTipText("Pausar reproducción");
            }
        });
        tbArtista.add(btnPausar);

        // Botón para detener la reproducción
        JButton btnDetener = new JButton("⏹ Detener");
        btnDetener.setToolTipText("Detener reproducción");
        btnDetener.addActionListener(evt -> {
            ReproductorAudio.detener();
            btnPausar.setText("⏸ Pausar");
            btnPausar.setToolTipText("Pausar reproducción");
        });
        tbArtista.add(btnDetener);

        // Crear el nodo raíz del árbol
        nodoRaiz = new DefaultMutableTreeNode("Artistas");

        // Crear el modelo del árbol
        arbol = new JTree(new DefaultTreeModel(nodoRaiz));
        JScrollPane spArbol = new JScrollPane(arbol);

        // Cargar los artistas desde el JSON y poblar el árbol
        cargarArtistas();

        // Agregar listener para detectar selección de nodos
        arbol.addTreeSelectionListener(new TreeSelectionListener() {
            @Override
            public void valueChanged(TreeSelectionEvent e) {
                mostrarFoto();
                mostrarLetra();
            }
        });

        // Componentes para despliegue de foto y letra
        pnlFoto = new JPanel(new BorderLayout());
        pnlLetra = new JPanel(new BorderLayout());

        lblFoto = new JLabel();
        lblFoto.setHorizontalAlignment(SwingConstants.CENTER);
        lblFoto.setVerticalAlignment(SwingConstants.CENTER);
        JScrollPane spFoto = new JScrollPane(lblFoto);

        pnlFoto.add(spFoto, BorderLayout.CENTER);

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

    /**
     * Lee el archivo Musiteca.json y puebla el JTree con los artistas y sus canciones.
     */
    private void cargarArtistas() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // Leer el JSON desde el classpath
            InputStream is = getClass().getResourceAsStream("/data/Musiteca.json");
            if (is == null) {
                JOptionPane.showMessageDialog(this, "No se encontró el archivo Musiteca.json");
                return;
            }

            Artistas musiteca = mapper.readValue(is, Artistas.class);
            is.close();

            List<Artista> listaArtistas = musiteca.getArtistas();

            for (Artista artista : listaArtistas) {
                // Crear nodo para el artista
                DefaultMutableTreeNode nodoArtista = new DefaultMutableTreeNode(artista);

                // Crear sub-nodos para cada canción del artista
                for (Cancion cancion : artista.getCanciones()) {
                    DefaultMutableTreeNode nodoCancion = new DefaultMutableTreeNode(cancion);
                    nodoArtista.add(nodoCancion);
                }

                nodoRaiz.add(nodoArtista);
            }

            // Actualizar el modelo del árbol
            ((DefaultTreeModel) arbol.getModel()).reload();

            // Expandir todos los nodos para que se vean artistas y canciones
            for (int i = 0; i < arbol.getRowCount(); i++) {
                arbol.expandRow(i);
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar los artistas: " + e.getMessage());
        }
    }

    /**
     * Obtiene el nombre del artista seleccionado en el árbol.
     * Si el nodo seleccionado es una canción, retorna el artista padre.
     * 
     * @return nombre del artista o null si no se puede determinar
     */
    private String obtenerNombreArtistaSeleccionado() {
        DefaultMutableTreeNode nodo = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodo == null || nodo == nodoRaiz) {
            return null;
        }

        Object userObject = nodo.getUserObject();

        if (userObject instanceof Artista) {
            return ((Artista) userObject).getNombre();
        } else if (userObject instanceof Cancion) {
            // Si es canción, el padre es el artista
            DefaultMutableTreeNode nodoPadre = (DefaultMutableTreeNode) nodo.getParent();
            if (nodoPadre != null && nodoPadre.getUserObject() instanceof Artista) {
                return ((Artista) nodoPadre.getUserObject()).getNombre();
            }
        }

        return null;
    }

    /**
     * Muestra la foto del artista seleccionado en el panel de foto.
     * La imagen se escala para ajustarse al tamaño del panel.
     */
    private void mostrarFoto() {
        String nombreArtista = obtenerNombreArtistaSeleccionado();
        if (nombreArtista == null) {
            lblFoto.setIcon(null);
            lblFoto.setText("");
            return;
        }

        // Construir la ruta de la imagen en el classpath
        String rutaImagen = "/assets/images/" + nombreArtista + ".jpeg";
        URL urlImagen = getClass().getResource(rutaImagen);

        if (urlImagen != null) {
            ImageIcon icono = new ImageIcon(urlImagen);
            // Escalar la imagen para que se ajuste al panel
            Image imagenEscalada = icono.getImage().getScaledInstance(350, 350, Image.SCALE_SMOOTH);
            lblFoto.setIcon(new ImageIcon(imagenEscalada));
            lblFoto.setText("");
        } else {
            lblFoto.setIcon(null);
            lblFoto.setText("No se encontró la foto de " + nombreArtista);
        }
    }

    /**
     * Reproduce la canción seleccionada en el árbol.
     * Si se seleccionó un artista en vez de una canción, muestra una advertencia.
     */
    private void btnReproducir() {
        DefaultMutableTreeNode nodo = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();

        if (nodo == null || nodo == nodoRaiz) {
            JOptionPane.showMessageDialog(this, "Seleccione una canción para reproducir.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object userObject = nodo.getUserObject();

        if (!(userObject instanceof Cancion)) {
            JOptionPane.showMessageDialog(this, "Seleccione una canción, no un artista.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cancion cancion = (Cancion) userObject;
        String rutaCancion = "/assets/songs/" + cancion.getTitulo() + ".mpeg";
        URL urlCancion = getClass().getResource(rutaCancion);

        if (urlCancion != null) {
            try {
                // Convertir la URL del recurso a ruta de archivo
                File archivoCancion = new File(urlCancion.toURI());
                ReproductorAudio.reproducir(archivoCancion.getAbsolutePath());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al reproducir: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "No se encontró el archivo de la canción: " + cancion.getTitulo(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Muestra la letra de la canción seleccionada en la pestaña de Letra.
     * Busca el archivo en /assets/lyrics/{titulo}.txt.
     * Si no existe, muestra los datos de la canción sin letra.
     */
    private void mostrarLetra() {
        DefaultMutableTreeNode nodo = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();

        if (nodo == null || nodo == nodoRaiz) {
            txtLetra.setText("");
            return;
        }

        Object userObject = nodo.getUserObject();

        if (userObject instanceof Cancion) {
            Cancion cancion = (Cancion) userObject;

            // Obtener el nombre del artista padre
            String nombreArtista = obtenerNombreArtistaSeleccionado();

            StringBuilder sb = new StringBuilder();
            sb.append("🎵 ").append(cancion.getTitulo()).append("\n");
            sb.append("🎤 ").append(nombreArtista != null ? nombreArtista : "Desconocido").append("\n");
            sb.append("⏱ ").append(cancion.getDuracion());
            sb.append("  |  📅 ").append(cancion.getAnio());
            sb.append("  |  🎶 ").append(cancion.getGenero()).append("\n");
            sb.append("\n─────────────────────────────\n\n");

            // Intentar cargar la letra desde /assets/lyrics/{titulo}.txt
            String rutaLetra = "/assets/lyrics/" + cancion.getTitulo() + ".txt";
            InputStream isLetra = getClass().getResourceAsStream(rutaLetra);

            if (isLetra != null) {
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                        new java.io.InputStreamReader(isLetra, java.nio.charset.StandardCharsets.UTF_8))) {
                    String linea;
                    while ((linea = reader.readLine()) != null) {
                        sb.append(linea).append("\n");
                    }
                } catch (IOException e) {
                    sb.append("Error al leer la letra: ").append(e.getMessage());
                }
            } else {
                sb.append("Letra no disponible.");
            }

            txtLetra.setText(sb.toString());
            txtLetra.setCaretPosition(0);
        } else if (userObject instanceof Artista) {
            Artista artista = (Artista) userObject;

            StringBuilder sb = new StringBuilder();
            sb.append("🎤 ").append(artista.getNombre()).append("\n\n");
            sb.append("Tipo: ").append(artista.getTipo()).append("\n");
            sb.append("País: ").append(artista.getPais()).append("\n");
            sb.append("Canciones: ").append(artista.getCanciones().size()).append("\n\n");

            sb.append("─── Lista de canciones ───\n");
            for (Cancion c : artista.getCanciones()) {
                sb.append("  • ").append(c.getTitulo());
                sb.append(" (").append(c.getDuracion()).append(")\n");
            }

            txtLetra.setText(sb.toString());
            txtLetra.setCaretPosition(0);
        }
    }

}
