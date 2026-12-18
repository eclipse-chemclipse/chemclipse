/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.swt.editors;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.notifier.UpdateNotifier;
import org.eclipse.chemclipse.msd.model.imaging.IMassSpectrumImage;
import org.eclipse.chemclipse.msd.model.imaging.IPixelMassSpectrum;
import org.eclipse.chemclipse.rcp.ui.icons.core.ApplicationImageFactory;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImage;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImageProvider;
import org.eclipse.chemclipse.support.ui.provider.AbstractLabelProvider;
import org.eclipse.chemclipse.swt.ui.components.InformationUI;
import org.eclipse.chemclipse.ux.extension.ui.swt.IExtendedPartUI;
import org.eclipse.core.runtime.OperationCanceledException;
import org.eclipse.draw2d.Graphics;
import org.eclipse.draw2d.LightweightSystem;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.jface.dialogs.ProgressMonitorDialog;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.ComboViewer;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.nebula.visualization.widgets.datadefinition.ColorMap;
import org.eclipse.nebula.visualization.widgets.datadefinition.ColorMap.PredefinedColorMap;
import org.eclipse.nebula.visualization.widgets.figures.IntensityGraphFigure;
import org.eclipse.nebula.visualization.widgets.figures.IntensityGraphFigure.GraphArea;
import org.eclipse.nebula.visualization.xygraph.figures.Axis;
import org.eclipse.nebula.visualization.xygraph.linearscale.Range;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

/**
 * Displays a mass spectrometry image as a heatmap of the total signal or of an m/z range.
 * A click on a pixel selects its mass spectrum.
 */
public class MassSpectrumImageUI extends Composite implements IExtendedPartUI {

	private static final Logger logger = Logger.getLogger(MassSpectrumImageUI.class);

	private static final String LABEL_AXIS_X = "X";
	private static final String LABEL_AXIS_Y = "Y";
	private static final String LABEL_TOTAL_SIGNAL = "TIC";
	private static final String DEFAULT_TOLERANCE = "0.5";
	private static final int CLICK_TOLERANCE = 2;

	private Button buttonToolbarInfo;
	private AtomicReference<InformationUI> toolbarInfo = new AtomicReference<>();
	private Text textIon;
	private Text textTolerance;
	private ComboViewer comboViewerLayer;
	private ComboViewer comboViewerColorMap;
	private Composite canvasArea;
	private Canvas canvas;
	private LightweightSystem lightweightSystem;
	private IntensityGraphFigure intensityGraphFigure;

	private IMassSpectrumImage image;
	private float[] signals = new float[0];
	private String signalLabel = LABEL_TOTAL_SIGNAL;
	/*
	 * The visible columns and rows, which is a part of the image after zooming.
	 */
	private int visibleColumns = 0;
	private int visibleRows = 0;

	public MassSpectrumImageUI(Composite parent, int style) {

		super(parent, style);
		createControl();
		addDisposeListener(_ -> intensityGraphFigure.dispose());
	}

	public void setInput(IMassSpectrumImage image) {

		this.image = image;
		List<Integer> layers = (image != null) ? image.getLayers() : List.of();
		comboViewerLayer.setInput(layers);
		comboViewerLayer.getCombo().setEnabled(layers.size() > 1);
		if(!layers.isEmpty()) {
			comboViewerLayer.setSelection(new StructuredSelection(layers.get(0)));
		}
		updateSignals();
	}

	@Override
	public boolean setFocus() {

		return canvas.setFocus();
	}

	private void createControl() {

		GridLayout gridLayout = new GridLayout(1, true);
		gridLayout.marginWidth = 0;
		gridLayout.marginLeft = 0;
		gridLayout.marginRight = 0;
		setLayout(gridLayout);

		createToolbarMain(this);
		createToolbarInfo(this);
		createCanvas(this);

		enableToolbar(toolbarInfo, buttonToolbarInfo, IApplicationImage.IMAGE_INFO, TOOLTIP_INFO, true);
	}

	private void createToolbarMain(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.horizontalAlignment = SWT.END;
		composite.setLayoutData(gridData);
		composite.setLayout(new GridLayout(8, false));

		buttonToolbarInfo = createButtonToggleToolbar(composite, toolbarInfo, IMAGE_INFO, TOOLTIP_INFO);
		createLabel(composite, "m/z");
		textIon = createText(composite, "", "Type in an m/z value and press Enter to display its ion image. The total signal is displayed if the field is empty.");
		textIon.setMessage(LABEL_TOTAL_SIGNAL);
		createLabel(composite, "±");
		textTolerance = createText(composite, DEFAULT_TOLERANCE, "The m/z tolerance of the ion image.");
		comboViewerLayer = createComboViewerLayer(composite);
		comboViewerColorMap = createComboViewerColorMap(composite);
		createButtonReset(composite);
	}

	private void createToolbarInfo(Composite parent) {

		InformationUI informationUI = new InformationUI(parent, SWT.NONE);
		informationUI.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		toolbarInfo.set(informationUI);
	}

	private void createLabel(Composite parent, String text) {

		Label label = new Label(parent, SWT.NONE);
		label.setText(text);
	}

	private Text createText(Composite parent, String value, String tooltip) {

		Text text = new Text(parent, SWT.BORDER);
		text.setText(value);
		text.setToolTipText(tooltip);
		GridData gridData = new GridData();
		gridData.widthHint = 80;
		text.setLayoutData(gridData);
		text.addListener(SWT.DefaultSelection, _ -> updateSignals());

		return text;
	}

	private ComboViewer createComboViewerLayer(Composite parent) {

		ComboViewer comboViewer = new ComboViewer(parent, SWT.READ_ONLY);
		Combo combo = comboViewer.getCombo();
		comboViewer.setContentProvider(ArrayContentProvider.getInstance());
		comboViewer.setLabelProvider(new AbstractLabelProvider() {

			@Override
			public String getText(Object element) {

				return "Layer " + element;
			}
		});

		combo.setToolTipText("Select the layer of the image.");
		GridData gridData = new GridData();
		gridData.widthHint = 100;
		combo.setLayoutData(gridData);
		combo.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				updateSignals();
			}
		});

		return comboViewer;
	}

	private ComboViewer createComboViewerColorMap(Composite parent) {

		ComboViewer comboViewer = new ComboViewer(parent, SWT.READ_ONLY);
		Combo combo = comboViewer.getCombo();
		comboViewer.setContentProvider(ArrayContentProvider.getInstance());
		comboViewer.setLabelProvider(new AbstractLabelProvider() {

			@Override
			public String getText(Object element) {

				if(element instanceof ColorMap colorMap) {
					return colorMap.getPredefinedColorMap().name();
				}
				return null;
			}
		});

		combo.setToolTipText("Select a color scheme.");
		GridData gridData = new GridData();
		gridData.widthHint = 150;
		combo.setLayoutData(gridData);
		combo.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				intensityGraphFigure.setColorMap(getColorMap());
				intensityGraphFigure.repaint();
			}
		});

		ColorMap[] input = new ColorMap[6];
		input[0] = new ColorMap(PredefinedColorMap.JET, true, true);
		input[1] = new ColorMap(PredefinedColorMap.ColorSpectrum, true, true);
		input[2] = new ColorMap(PredefinedColorMap.Cool, true, true);
		input[3] = new ColorMap(PredefinedColorMap.GrayScale, true, true);
		input[4] = new ColorMap(PredefinedColorMap.Hot, true, true);
		input[5] = new ColorMap(PredefinedColorMap.Shaded, true, true);
		comboViewer.setInput(input);
		combo.select(0);

		return comboViewer;
	}

	private void createButtonReset(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Display the total signal.");
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_RESET, IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				textIon.setText("");
				textTolerance.setText(DEFAULT_TOLERANCE);
				updateSignals();
			}
		});
	}

	private void createCanvas(Composite parent) {

		/*
		 * The canvas is sized manually, so that the pixels of the image are squares.
		 */
		canvasArea = new Composite(parent, SWT.NONE);
		canvasArea.setLayoutData(new GridData(GridData.FILL_BOTH));
		canvas = new Canvas(canvasArea, SWT.BORDER);
		canvasArea.addListener(SWT.Resize, _ -> layoutCanvas());

		lightweightSystem = new LightweightSystem(canvas);
		intensityGraphFigure = new IntensityGraphFigure() {

			@Override
			public void paint(Graphics graphics) {

				/*
				 * Each pixel is drawn as a square. The measured signals are not smoothed.
				 */
				graphics.setInterpolation(SWT.NONE);
				super.paint(graphics);
			}
		};
		initializeAxis(intensityGraphFigure.getXAxis(), LABEL_AXIS_X);
		initializeAxis(intensityGraphFigure.getYAxis(), LABEL_AXIS_Y);
		intensityGraphFigure.addCroppedDataSizeListener((croppedDataWidth, croppedDataHeight) -> {
			visibleColumns = croppedDataWidth;
			visibleRows = croppedDataHeight;
			if(!canvas.isDisposed()) {
				canvas.getDisplay().asyncExec(this::layoutCanvas);
			}
		});
		/*
		 * The figure consumes the mouse events to zoom, hence the click is detected on the canvas.
		 */
		canvas.addMouseListener(new MouseAdapter() {

			private org.eclipse.swt.graphics.Point pressed = null;

			@Override
			public void mouseDown(MouseEvent e) {

				pressed = (e.button == 1) ? new org.eclipse.swt.graphics.Point(e.x, e.y) : null;
			}

			@Override
			public void mouseUp(MouseEvent e) {

				if(pressed != null && Math.abs(e.x - pressed.x) <= CLICK_TOLERANCE && Math.abs(e.y - pressed.y) <= CLICK_TOLERANCE) {
					selectPixel(e.x, e.y);
				}
				pressed = null;
			}
		});
	}

	/**
	 * The axes start and end between two pixels, hence these fractional values are not labeled.
	 */
	private void initializeAxis(Axis axis, String title) {

		axis.setTitle(title);
		axis.setShowMinLabel(false);
		axis.setShowMaxLabel(false);
	}

	private void layoutCanvas() {

		if(canvas.isDisposed()) {
			return;
		}

		Rectangle area = canvasArea.getClientArea();
		int width = area.width;
		int height = area.height;
		if(visibleColumns > 0 && visibleRows > 0) {
			Dimension insets = intensityGraphFigure.getGraphAreaInsets();
			double scale = Math.min((area.width - insets.width) / (double)visibleColumns, (area.height - insets.height) / (double)visibleRows);
			if(scale > 0) {
				width = (int)Math.round(visibleColumns * scale) + insets.width;
				height = (int)Math.round(visibleRows * scale) + insets.height;
			}
		}
		canvas.setBounds(area.x, area.y, width, height);
	}

	private void updateSignals() {

		if(image == null || image.isEmpty()) {
			signals = new float[0];
			clear();
			toolbarInfo.get().setText("--");
			return;
		}

		int layer = getLayer();
		Double ion = parseValue(textIon);
		Double tolerance = parseValue(textTolerance);
		if(ion == null) {
			signals = image.getTotalSignals(layer);
			signalLabel = LABEL_TOTAL_SIGNAL;
		} else {
			double delta = (tolerance != null) ? Math.abs(tolerance) : 0;
			float[] ionSignals = extractIonSignals(layer, ion - delta, ion + delta);
			if(ionSignals == null) {
				return;
			}
			signals = ionSignals;
			signalLabel = "m/z " + ion + " ± " + delta;
		}

		setImage();
		updateInfo(null);
	}

	/**
	 * Returns null if the extraction has been canceled.
	 */
	private float[] extractIonSignals(int layer, double startIon, double stopIon) {

		AtomicReference<float[]> ionSignals = new AtomicReference<>();
		ProgressMonitorDialog dialog = new ProgressMonitorDialog(getShell());
		try {
			dialog.run(true, true, monitor -> {
				try {
					ionSignals.set(image.getIonSignals(layer, startIon, stopIon, monitor));
				} catch(OperationCanceledException e) {
					logger.info(e);
				}
			});
		} catch(InvocationTargetException e) {
			logger.warn(e);
		} catch(InterruptedException e) {
			logger.warn(e);
			Thread.currentThread().interrupt();
		}

		return ionSignals.get();
	}

	/**
	 * Returns null if the field is empty or contains no number.
	 */
	private Double parseValue(Text text) {

		Double value = null;
		String content = text.getText().trim().replace(',', '.');
		boolean valid = true;
		if(!content.isEmpty()) {
			try {
				value = Double.valueOf(content);
			} catch(NumberFormatException e) {
				valid = false;
			}
		}
		text.setForeground(valid ? null : text.getDisplay().getSystemColor(SWT.COLOR_RED));

		return value;
	}

	private int getLayer() {

		if(comboViewerLayer.getStructuredSelection().getFirstElement() instanceof Integer layer) {
			return layer;
		}
		return 0;
	}

	private ColorMap getColorMap() {

		if(comboViewerColorMap.getStructuredSelection().getFirstElement() instanceof ColorMap colorMap) {
			return colorMap;
		}
		return new ColorMap(PredefinedColorMap.JET, true, true);
	}

	private void setImage() {

		try {
			/*
			 * First clear the graph figure.
			 * If a previous data width or height is lower than the newer data, it could crash.
			 */
			clear();

			int width = image.getWidth();
			int height = image.getHeight();
			float maximum = 0;
			for(float signal : signals) {
				maximum = Math.max(maximum, signal);
			}
			/*
			 * The ticks are located at the center of the pixels.
			 * The first pixel row is displayed at the top.
			 */
			intensityGraphFigure.getXAxis().setRange(new Range(image.getStartX() - 0.5d, image.getStartX() + width - 0.5d));
			intensityGraphFigure.getYAxis().setRange(new Range(image.getStartY() + height - 0.5d, image.getStartY() - 0.5d));
			intensityGraphFigure.setMin(0);
			intensityGraphFigure.setMax(maximum > 0 ? maximum : 1);
			intensityGraphFigure.setDataWidth(width);
			intensityGraphFigure.setDataHeight(height);
			intensityGraphFigure.setColorMap(getColorMap());

			lightweightSystem.setContents(intensityGraphFigure);
			intensityGraphFigure.setDataArray(signals);
			intensityGraphFigure.repaint();

			visibleColumns = width - intensityGraphFigure.getCropLeft() - intensityGraphFigure.getCropRight();
			visibleRows = height - intensityGraphFigure.getCropTop() - intensityGraphFigure.getCropBottom();
			layoutCanvas();
		} catch(Exception e) {
			logger.warn(e);
			clear();
		}
	}

	private void clear() {

		visibleColumns = 0;
		visibleRows = 0;
		intensityGraphFigure.setMin(0);
		intensityGraphFigure.setMax(0);
		intensityGraphFigure.setDataWidth(0);
		intensityGraphFigure.setDataHeight(0);
		intensityGraphFigure.setDataArray(new float[0]);
		lightweightSystem.setContents(intensityGraphFigure);
		intensityGraphFigure.repaint();
	}

	private void selectPixel(int x, int y) {

		if(image == null || image.isEmpty()) {
			return;
		}

		GraphArea graphArea = intensityGraphFigure.getGraphArea();
		if(!graphArea.getClientArea().contains(x, y)) {
			return;
		}

		Point location = graphArea.getDataLocation(x, y);
		int column = location.x + intensityGraphFigure.getCropLeft();
		int row = location.y + intensityGraphFigure.getCropTop();
		int index = row * image.getWidth() + column;
		if(column < 0 || column >= image.getWidth() || row < 0 || row >= image.getHeight() || index >= signals.length) {
			return;
		}

		int pixelX = image.getStartX() + column;
		int pixelY = image.getStartY() + row;
		updateInfo("X " + pixelX + ", Y " + pixelY + ": " + signals[index]);
		IPixelMassSpectrum massSpectrum = image.getPixel(pixelX, pixelY, getLayer());
		if(massSpectrum != null) {
			UpdateNotifier.update(massSpectrum);
		}
	}

	private void updateInfo(String pixelInfo) {

		StringBuilder builder = new StringBuilder();
		builder.append(image.getName());
		builder.append(" | ");
		builder.append(image.getWidth()).append(" x ").append(image.getHeight()).append(" Pixels");
		builder.append(" | ");
		builder.append(signalLabel);
		if(pixelInfo != null) {
			builder.append(" | ");
			builder.append(pixelInfo);
		}
		toolbarInfo.get().setText(builder.toString());
	}
}
