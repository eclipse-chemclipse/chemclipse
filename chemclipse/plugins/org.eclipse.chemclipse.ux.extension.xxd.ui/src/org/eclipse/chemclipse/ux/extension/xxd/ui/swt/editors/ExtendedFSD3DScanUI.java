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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.chemclipse.fsd.model.core.ISignalFSD;
import org.eclipse.chemclipse.fsd.model.core.ISpectrumFSD;
import org.eclipse.chemclipse.support.ui.provider.AbstractLabelProvider;
import org.eclipse.chemclipse.swt.ui.components.InformationUI;
import org.eclipse.chemclipse.ux.extension.ui.swt.IExtendedPartUI;
import org.eclipse.draw2d.LightweightSystem;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.ComboViewer;
import org.eclipse.nebula.visualization.widgets.datadefinition.ColorMap;
import org.eclipse.nebula.visualization.widgets.datadefinition.ColorMap.PredefinedColorMap;
import org.eclipse.nebula.visualization.widgets.datadefinition.FloatArrayWrapper;
import org.eclipse.nebula.visualization.widgets.figures.IntensityGraphFigure;
import org.eclipse.nebula.visualization.xygraph.linearscale.Range;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;

public class ExtendedFSD3DScanUI extends Composite implements IExtendedPartUI {

	private static final String LABEL_AXIS_X = "Emission Wavelength [nm]";
	private static final String LABEL_AXIS_Y = "Excitation Wavelength [nm]";

	private Button buttonToolbarInfo;
	private AtomicReference<InformationUI> toolbarInfo = new AtomicReference<>();
	private LightweightSystem lightweightSystem;
	private IntensityGraphFigure intensityGraphFigure;
	private ColorMap colorMap = new ColorMap(PredefinedColorMap.JET, true, true);

	private List<ISpectrumFSD> spectra = new ArrayList<>();

	public ExtendedFSD3DScanUI(Composite parent, int style) {

		super(parent, style);
		createControl();
		addDisposeListener(_ -> intensityGraphFigure.dispose());
	}

	public void update(List<ISpectrumFSD> spectra) {

		this.spectra.clear();
		if(spectra != null) {
			this.spectra.addAll(spectra);
		}
		updateSpectra();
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

		initialize();
	}

	private void initialize() {

		enableToolbar(toolbarInfo, buttonToolbarInfo, IMAGE_INFO, TOOLTIP_INFO, true);
	}

	private void createToolbarMain(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.horizontalAlignment = SWT.END;
		composite.setLayoutData(gridData);
		composite.setLayout(new GridLayout(2, false));

		buttonToolbarInfo = createButtonToggleToolbar(composite, toolbarInfo, IMAGE_INFO, TOOLTIP_INFO);
		createColorMapComboViewer(composite);
	}

	private void createToolbarInfo(Composite parent) {

		InformationUI informationUI = new InformationUI(parent, SWT.NONE);
		informationUI.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		toolbarInfo.set(informationUI);
	}

	private ComboViewer createColorMapComboViewer(Composite parent) {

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
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.widthHint = 150;
		combo.setLayoutData(gridData);
		combo.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				Object object = comboViewer.getStructuredSelection().getFirstElement();
				if(object instanceof ColorMap selectedColorMap) {
					colorMap = selectedColorMap;
					intensityGraphFigure.setColorMap(colorMap);
					intensityGraphFigure.repaint();
				}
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

	private Canvas createCanvas(Composite parent) {

		Canvas canvas = new Canvas(parent, SWT.FILL | SWT.BORDER);
		canvas.setLayoutData(new GridData(GridData.FILL_BOTH));

		lightweightSystem = new LightweightSystem(canvas);
		intensityGraphFigure = new IntensityGraphFigure();
		intensityGraphFigure.getXAxis().setTitle(LABEL_AXIS_X);
		intensityGraphFigure.getYAxis().setTitle(LABEL_AXIS_Y);

		return canvas;
	}

	private void updateSpectra() {

		/*
		 * Sort the spectra by their excitation wavelength.
		 * Each spectrum contains the emission scan of one excitation wavelength.
		 */
		List<ISpectrumFSD> excitationSpectra = new ArrayList<>();
		for(ISpectrumFSD spectrumFSD : spectra) {
			if(!spectrumFSD.getExcitation().isEmpty() && !spectrumFSD.getEmission().isEmpty()) {
				excitationSpectra.add(spectrumFSD);
			}
		}
		excitationSpectra.sort((s1, s2) -> Float.compare(s1.getExcitation().first().getWavelength(), s2.getExcitation().first().getWavelength()));
		/*
		 * Collect the distinct emission wavelengths.
		 */
		TreeSet<Float> emissionWavelengths = new TreeSet<>();
		for(ISpectrumFSD spectrumFSD : excitationSpectra) {
			for(ISignalFSD signalFSD : spectrumFSD.getEmission()) {
				emissionWavelengths.add(signalFSD.getWavelength());
			}
		}

		int dataWidth = emissionWavelengths.size(); // x -> emission wavelengths
		int dataHeight = excitationSpectra.size(); // y -> excitation wavelengths
		if(dataWidth <= 1 || dataHeight <= 1) {
			toolbarInfo.get().setText("--");
			clear();
			return;
		}

		float[] heatmapData = new float[dataWidth * dataHeight];
		int i = 0;
		for(int row = dataHeight - 1; row >= 0; row--) {
			/*
			 * The first data row is displayed at the top (max y).
			 */
			ISpectrumFSD spectrumFSD = excitationSpectra.get(row);
			Map<Float, Double> intensities = new HashMap<>();
			for(ISignalFSD signalFSD : spectrumFSD.getEmission()) {
				intensities.put(signalFSD.getWavelength(), signalFSD.getIntensity());
			}
			for(Float emissionWavelength : emissionWavelengths) {
				Double intensity = intensities.get(emissionWavelength);
				heatmapData[i] = (intensity != null) ? intensity.floatValue() : 0.0f;
				i++;
			}
		}

		float maxIntensity = -Float.MAX_VALUE;
		float minIntensity = Float.MAX_VALUE;
		for(float value : heatmapData) {
			minIntensity = Float.min(minIntensity, value);
			maxIntensity = Float.max(maxIntensity, value);
		}

		double startExcitation = excitationSpectra.get(0).getExcitation().first().getWavelength();
		double stopExcitation = excitationSpectra.get(dataHeight - 1).getExcitation().first().getWavelength();

		toolbarInfo.get().setText("Spectra: " + dataHeight + " | Excitation: " + startExcitation + "–" + stopExcitation + " nm | Emission: " + emissionWavelengths.first() + "–" + emissionWavelengths.last() + " nm");

		try {
			/*
			 * First clear the graph figure.
			 * If a previous data width or height is lower than the newer data, it could crash.
			 */
			clear();
			intensityGraphFigure.getXAxis().setRange(new Range(emissionWavelengths.first(), emissionWavelengths.last()));
			intensityGraphFigure.getYAxis().setRange(new Range(startExcitation, stopExcitation));

			intensityGraphFigure.setMin(minIntensity);
			intensityGraphFigure.setMax(maxIntensity);

			intensityGraphFigure.setDataWidth(dataWidth);
			intensityGraphFigure.setDataHeight(dataHeight);

			intensityGraphFigure.getXAxis().setTitle(LABEL_AXIS_X);
			intensityGraphFigure.getYAxis().setTitle(LABEL_AXIS_Y);

			intensityGraphFigure.setColorMap(colorMap);
			/*
			 * Set the heatmap data.
			 */
			lightweightSystem.setContents(intensityGraphFigure);
			intensityGraphFigure.setDataArray(new FloatArrayWrapper(heatmapData));
			intensityGraphFigure.repaint();
		} catch(Exception e) {
			clear();
		}
	}

	private void clear() {

		float[] heatmapData = new float[0];
		intensityGraphFigure.setMin(0);
		intensityGraphFigure.setMax(0);
		intensityGraphFigure.setDataWidth(0);
		intensityGraphFigure.setDataHeight(0);
		intensityGraphFigure.setDataArray(heatmapData);
		lightweightSystem.setContents(intensityGraphFigure);
		intensityGraphFigure.repaint();
	}
}
