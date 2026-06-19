package io.github.guiritter.color_average_calculator;

import static io.github.guiritter.graphical_user_interface.LabelledComponentFactory.buildFileChooser;
import static io.github.guiritter.graphical_user_interface.LabelledComponentFactory.buildLabelledComponent;
import static java.awt.image.BufferedImage.TYPE_4BYTE_ABGR;
import static java.lang.System.exit;
import static javax.swing.JOptionPane.showMessageDialog;
import static javax.swing.JOptionPane.WARNING_MESSAGE;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import io.github.guiritter.graphical_user_interface.FileChooserResponse;

public class ColorAverageCalculator {

	private static final int HALF_PADDING = 5;

	private static final int FULL_PADDING = 2 * HALF_PADDING;

	static {
		JFrame.setDefaultLookAndFeelDecorated(true);
		JDialog.setDefaultLookAndFeelDecorated(true);
	}

	private static final GridBagConstraints buildGBC(int y, int topPadding, int bottomPadding) {
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = y;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		gbc.insets = new Insets(topPadding, FULL_PADDING, bottomPadding, FULL_PADDING);
		return gbc;
	}

	public static void main(String args[]) {
		JFrame frame = new JFrame("Color Average Calculator");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(new GridBagLayout());

		int y = 0;
		// List<JTextField> textfieldList = new LinkedList<>();

		AtomicReference<File> file = new AtomicReference<>();
		frame.getContentPane().add(buildFileChooser(
				"Select Image File",
				SwingConstants.CENTER,
				SwingConstants.LEFT,
				0,
				JFileChooser.FILES_ONLY,
				(FileChooserResponse response) -> {
					if ((response.state == JFileChooser.APPROVE_OPTION)
							&& (response.selectedFile != null)) {
						file.set(response.selectedFile);
					} else {
						file.set(null);
					}
				}), buildGBC(y++, FULL_PADDING, HALF_PADDING));

		JButton computeButton = new JButton("Compute");
		computeButton.addActionListener(actionEvent -> {
			BufferedImage image;
			try {
				image = ImageIO.read(file.get());
			} catch (IOException e) {
				e.printStackTrace();
				exit(1);
				return;
			}

			image.getType();

			if (image.getType() != TYPE_4BYTE_ABGR) {
				showMessageDialog(
						frame,
						"Unsupported image type: " + image.getType(),
						"Warning",
						WARNING_MESSAGE);
				return;
			}

			var raster = image.getRaster();

			var width = raster.getWidth();
			var height = raster.getHeight();

			int pY, pX;

			double a, r, g, b;

			for (pY = 0; pY < height; pY++) {
				for (pX = 0; pX < width; pX++) {
					// TODO test if it's possible to reuse the same array for each pixel
					var pixel = raster.getPixel(pX, pY, new int[4]);

					r = ((double) pixel[0]) / 255.0;
					g = ((double) pixel[1]) / 255.0;
					b = ((double) pixel[2]) / 255.0;
					a = ((double) pixel[3]) / 255.0;

					System.out.println(pixel[0] + " " + pixel[1] + " " + pixel[2] + " " + pixel[3]);
				}
			}
		});

		frame.getContentPane().add(computeButton, buildGBC(y++, HALF_PADDING, HALF_PADDING));

		JTextArea outputArea = new JTextArea();
		outputArea.setRows(3);

		frame.getContentPane().add(buildLabelledComponent(
				"Output",
				outputArea,
				SwingConstants.CENTER,
				SwingConstants.LEFT,
				0), buildGBC(y++, HALF_PADDING, FULL_PADDING));

		frame.setVisible(true);
		frame.pack();
		frame.setLocationRelativeTo(null);
	}
}
