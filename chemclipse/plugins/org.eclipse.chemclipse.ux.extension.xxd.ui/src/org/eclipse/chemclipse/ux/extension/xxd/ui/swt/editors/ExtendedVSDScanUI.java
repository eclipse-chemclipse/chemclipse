/*******************************************************************************
 * Copyright (c) 2018, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Christoph Läubrich - adjsut to new API
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.swt.editors;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.targets.TargetSupport;
import org.eclipse.chemclipse.processing.core.DefaultProcessingResult;
import org.eclipse.chemclipse.processing.supplier.AbstractProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplier.SupplierType;
import org.eclipse.chemclipse.processing.supplier.IProcessSupplierContext;
import org.eclipse.chemclipse.processing.supplier.IProcessorPreferences;
import org.eclipse.chemclipse.processing.supplier.ProcessExecutionContext;
import org.eclipse.chemclipse.processing.system.ProcessSettingsSupport;
import org.eclipse.chemclipse.processing.ui.support.ProcessingInfoPartSupport;
import org.eclipse.chemclipse.rcp.ui.icons.core.ApplicationImageFactory;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImage;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImageProvider;
import org.eclipse.chemclipse.swt.ui.preferences.PreferencePageSystem;
import org.eclipse.chemclipse.swt.ui.support.Colors;
import org.eclipse.chemclipse.ux.extension.ui.editors.ProcessorSupplierMenuEntry;
import org.eclipse.chemclipse.ux.extension.ui.methods.SettingsWizard;
import org.eclipse.chemclipse.ux.extension.ui.swt.IExtendedPartUI;
import org.eclipse.chemclipse.ux.extension.xxd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.xxd.ui.charts.ChartSupport;
import org.eclipse.chemclipse.ux.extension.xxd.ui.charts.ChartVSD;
import org.eclipse.chemclipse.ux.extension.xxd.ui.charts.ChromatogramChart;
import org.eclipse.chemclipse.ux.extension.xxd.ui.internal.listener.PeakLabelMarker;
import org.eclipse.chemclipse.ux.extension.xxd.ui.preferences.PreferencePageChromatogram;
import org.eclipse.chemclipse.ux.extension.xxd.ui.preferences.PreferenceSupplier;
import org.eclipse.chemclipse.vsd.model.core.ISignalInfrared;
import org.eclipse.chemclipse.vsd.model.core.ISignalVSD;
import org.eclipse.chemclipse.vsd.model.core.ISpectrumVSD;
import org.eclipse.chemclipse.vsd.model.core.InfraredSpectrumPeak;
import org.eclipse.chemclipse.vsd.model.core.Ordinate;
import org.eclipse.chemclipse.vsd.model.supplier.ISpectrumProcessSupplier;
import org.eclipse.chemclipse.xxd.process.comparators.CategoryNameComparator;
import org.eclipse.chemclipse.xxd.process.support.ProcessTypeSupport;
import org.eclipse.chemclipse.xxd.process.ui.support.ProcessorMenuBlacklist;
import org.eclipse.jface.dialogs.ProgressMonitorDialog;
import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swtchart.ILineSeries.PlotSymbolType;
import org.eclipse.swtchart.IPlotArea;
import org.eclipse.swtchart.LineStyle;
import org.eclipse.swtchart.extensions.core.IChartSettings;
import org.eclipse.swtchart.extensions.core.ISeriesData;
import org.eclipse.swtchart.extensions.core.RangeRestriction;
import org.eclipse.swtchart.extensions.core.SeriesData;
import org.eclipse.swtchart.extensions.linecharts.ILineSeriesData;
import org.eclipse.swtchart.extensions.linecharts.ILineSeriesSettings;
import org.eclipse.swtchart.extensions.linecharts.LineSeriesData;
import org.eclipse.swtchart.extensions.menu.IChartMenuEntry;

public class ExtendedVSDScanUI extends Composite implements IExtendedPartUI {

	private static final Logger logger = Logger.getLogger(ExtendedVSDScanUI.class);

	private static final String SERIES_ID_PEAKS = "Peaks";
	/*
	 * The share of the plot height that is reserved for the labels of the peaks,
	 * so that they are not cut off. Long labels get more space up to the maximum.
	 */
	private static final double LABEL_SPACE_MIN = 0.2d;
	private static final double LABEL_SPACE_MAX = 0.6d;
	private static final int LABEL_GAP = 4;

	private ChartVSD chartVSD;
	private PeakLabelMarker peakLabelMarker;
	private ISpectrumVSD spectrumVSD;

	private Label labelDataInfo;
	private boolean showRawData = false;
	private boolean showAbsorbance = false;
	private Button buttonRawProcessed;

	private final IProcessSupplierContext processTypeSupport = new ProcessTypeSupport();
	private final List<IChartMenuEntry> cachedMenuEntries = new ArrayList<>();
	private final IPreferenceStore preferenceStore = Activator.getDefault().getPreferenceStore();

	public ExtendedVSDScanUI(Composite parent, int style) {

		super(parent, style);
		createControl();
	}

	public void update(ISpectrumVSD spectrumVSD) {

		this.spectrumVSD = spectrumVSD;
		if(spectrumVSD != null) {
			showRawData = spectrumVSD.getScanVSD().getProcessedSignals().isEmpty();
			buttonRawProcessed.setEnabled(spectrumVSD.getScanVSD().getRawSignals().length > 0);
		}
		updateChart();
	}

	private void updateChart() {

		/*
		 * The menu and the label space are part of the
		 * chart settings, which are applied by modifying the chart.
		 */
		updateMenu();
		updateLabelSpace();
		chartVSD.modifyChart(showRawData, showAbsorbance);
		updateScan();
	}

	private void updateMenu() {

		IChartSettings chartSettings = chartVSD.getChartSettings();
		for(IChartMenuEntry cachedEntry : cachedMenuEntries) {
			chartSettings.removeMenuEntry(cachedEntry);
		}
		cachedMenuEntries.clear();

		if(spectrumVSD != null && !showRawData) {
			List<IProcessSupplier<?>> processSuppliers = new ArrayList<>(processTypeSupport.getSupplier(this::isValidSupplier));
			processSuppliers.sort(new CategoryNameComparator());
			for(IProcessSupplier<?> processSupplier : processSuppliers) {
				IChartMenuEntry chartMenuEntry = new ProcessorSupplierMenuEntry<>(processSupplier, processTypeSupport, this::executeSupplier);
				cachedMenuEntries.add(chartMenuEntry);
				chartSettings.addMenuEntry(chartMenuEntry);
			}
		}
	}

	private boolean isValidSupplier(IProcessSupplier<?> supplier) {

		if(supplier.getType() == SupplierType.STRUCTURAL) {
			return false;
		}

		if(ProcessorMenuBlacklist.contains(supplier)) {
			return false;
		}

		if(supplier instanceof ISpectrumProcessSupplier<?> spectrumProcessSupplier) {
			return spectrumProcessSupplier.isValidFor(spectrumVSD, getOrdinate());
		}

		return false;
	}

	private <C> void executeSupplier(IProcessSupplier<C> processSupplier, IProcessSupplierContext processSupplierContext) {

		DefaultProcessingResult<Object> processingInfo = new DefaultProcessingResult<>();
		try {
			Shell shell = getShell();
			IProcessorPreferences<C> settings = SettingsWizard.getSettings(shell, ProcessSettingsSupport.getWorkspacePreferences(processSupplier), true);
			if(settings == null) {
				return;
			}

			ISpectrumVSD spectrum = spectrumVSD;
			ProgressMonitorDialog dialog = new ProgressMonitorDialog(shell);
			dialog.run(true, true, monitor -> AbstractProcessSupplier.applyProcessor(settings, ISpectrumProcessSupplier.createConsumer(spectrum), new ProcessExecutionContext(monitor, processingInfo, processSupplierContext)));
			updateChart();
		} catch(IOException e) {
			processingInfo.addErrorMessage(processSupplier.getName(), "The processor can't be applied.");
			logger.error(e);
		} catch(InvocationTargetException e) {
			processingInfo.addErrorMessage(processSupplier.getName(), "The processor has failed.");
			logger.warn(e.getCause());
		} catch(InterruptedException e) {
			logger.warn(e);
			Thread.currentThread().interrupt();
		}
		ProcessingInfoPartSupport.getInstance().update(processingInfo, true);
	}

	private void updateLabelSpace() {

		double extendMinY = 0.0d;
		double extendMaxY = 0.0d;

		if(isShowPeaks()) {
			Ordinate ordinate = getOrdinate();
			double minimum = Double.POSITIVE_INFINITY;
			double maximum = Double.NEGATIVE_INFINITY;
			for(ISignalVSD signal : spectrumVSD.getScanVSD().getProcessedSignals()) {
				double value = ordinate.getValue(signal);
				if(Double.isFinite(value)) {
					minimum = Math.min(minimum, value);
					maximum = Math.max(maximum, value);
				}
			}

			if(minimum < maximum) {
				/*
				 * The chart moves a limit away from zero by the extension.
				 * Hence, the sign is switched if the limit is on the other side of zero.
				 */
				double share = getLabelShare(ordinate);
				double space = (maximum - minimum) * share / (1.0d - share);
				if(ordinate == Ordinate.TRANSMITTANCE) {
					extendMinY = minimum > 0.0d ? space : -space;
				} else {
					extendMaxY = maximum > 0.0d ? space : -space;
				}
			}
		}

		RangeRestriction rangeRestriction = chartVSD.getChartSettings().getRangeRestriction();
		rangeRestriction.setExtendTypeY(RangeRestriction.ExtendType.ABSOLUTE);
		rangeRestriction.setExtendMinY(extendMinY);
		rangeRestriction.setExtendMaxY(extendMaxY);
	}

	/*
	 * The labels are rotated, hence the space depends on the longest label and on the height of the plot.
	 */
	private double getLabelShare(Ordinate ordinate) {

		double share = peakLabelMarker.getLabelShare(getLabels(getPeaks(ordinate)), getLabelOffset());
		return Math.min(LABEL_SPACE_MAX, Math.max(LABEL_SPACE_MIN, share));
	}

	private boolean isShowPeaks() {

		return spectrumVSD != null && !showRawData && !spectrumVSD.getPeaks().isEmpty();
	}

	/*
	 * Only infrared signals can be displayed as transmittance or absorbance.
	 */
	private Ordinate getOrdinate() {

		if(spectrumVSD != null) {
			TreeSet<ISignalVSD> signals = spectrumVSD.getScanVSD().getProcessedSignals();
			if(!signals.isEmpty() && !(signals.first() instanceof ISignalInfrared)) {
				return Ordinate.SCATTERING;
			}
		}

		return showAbsorbance ? Ordinate.ABSORBANCE : Ordinate.TRANSMITTANCE;
	}

	private void updateScan() {

		chartVSD.deleteSeries();
		peakLabelMarker.clear();
		String dataInfo = showRawData ? "Raw Data" : "Processed Data";

		if(spectrumVSD != null) {
			/*
			 * Get the data.
			 */
			dataInfo += " | Rotation Angle: " + spectrumVSD.getScanVSD().getRotationAngle() + "°";

			List<ILineSeriesData> lineSeriesDataList = new ArrayList<>();
			ILineSeriesData lineSeriesData;
			ILineSeriesSettings lineSeriesSettings;

			if(showRawData) {
				/*
				 * Raw and Background Data
				 */
				lineSeriesData = new LineSeriesData(getSeriesData(spectrumVSD, "Raw Signals", true));
				lineSeriesSettings = lineSeriesData.getSettings();
				lineSeriesSettings.setLineColor(Colors.RED);
				lineSeriesSettings.setEnableArea(false);
				lineSeriesDataList.add(lineSeriesData);

				lineSeriesData = new LineSeriesData(getSeriesData(spectrumVSD, "Background Signals", false));
				lineSeriesSettings = lineSeriesData.getSettings();
				lineSeriesSettings.setEnableArea(false);
				lineSeriesDataList.add(lineSeriesData);
			} else {
				/*
				 * Processed Data
				 */
				lineSeriesData = new LineSeriesData(getSeriesDataProcessed(spectrumVSD, "Processed Data"));
				lineSeriesSettings = lineSeriesData.getSettings();
				lineSeriesSettings.setLineColor(Colors.RED);
				lineSeriesSettings.setEnableArea(false);
				lineSeriesDataList.add(lineSeriesData);

				addPeaks(lineSeriesDataList);
			}

			chartVSD.addSeriesData(lineSeriesDataList);
		}

		/*
		 * Applying the chart settings must not lead to a marker that is registered twice.
		 */
		IPlotArea plotArea = chartVSD.getBaseChart().getPlotArea();
		plotArea.removeCustomPaintListener(peakLabelMarker);
		plotArea.addCustomPaintListener(peakLabelMarker);

		labelDataInfo.setText(dataInfo);
	}

	/*
	 * The peaks are marked like those of a chromatogram. The label is placed
	 * on the side the band points to, which is down in transmittance and up otherwise.
	 */
	private void addPeaks(List<ILineSeriesData> lineSeriesDataList) {

		if(!isShowPeaks()) {
			return;
		}

		Ordinate ordinate = getOrdinate();
		List<InfraredSpectrumPeak> peaks = getPeaks(ordinate);
		int size = peaks.size();
		double[] xSeries = new double[size];
		double[] ySeries = new double[size];
		for(int i = 0; i < size; i++) {
			InfraredSpectrumPeak peak = peaks.get(i);
			xSeries[i] = peak.getWavenumber();
			ySeries[i] = ordinate.getValue(peak.getSignal());
		}

		boolean labelBelow = ordinate == Ordinate.TRANSMITTANCE;
		int symbolSize = preferenceStore.getInt(PreferenceSupplier.P_CHROMATOGRAM_PEAK_LABEL_SYMBOL_SIZE);
		Color color = ChartSupport.getThemeColor(ChromatogramChart.COLOR_PEAKS_ACTIVE_NORMAL);

		ILineSeriesData lineSeriesData = new LineSeriesData(new SeriesData(xSeries, ySeries, SERIES_ID_PEAKS));
		ILineSeriesSettings lineSeriesSettings = lineSeriesData.getSettings();
		lineSeriesSettings.setEnableArea(false);
		lineSeriesSettings.setLineStyle(LineStyle.NONE);
		lineSeriesSettings.setSymbolType(labelBelow ? PlotSymbolType.TRIANGLE : PlotSymbolType.INVERTED_TRIANGLE);
		lineSeriesSettings.setSymbolSize(symbolSize);
		lineSeriesSettings.setSymbolColor(color);
		lineSeriesSettings.setLineColor(color);
		lineSeriesDataList.add(lineSeriesData);

		peakLabelMarker.setLabels(SERIES_ID_PEAKS, getLabels(peaks), labelBelow, getLabelOffset());
	}

	/*
	 * Only peaks with a defined value in the ordinate can be displayed.
	 */
	private List<InfraredSpectrumPeak> getPeaks(Ordinate ordinate) {

		List<InfraredSpectrumPeak> peaks = new ArrayList<>();
		for(InfraredSpectrumPeak peak : spectrumVSD.getPeaks()) {
			if(Double.isFinite(ordinate.getValue(peak.getSignal()))) {
				peaks.add(peak);
			}
		}

		return peaks;
	}

	/*
	 * The label is the best target, hence peaks that are not identified yet are only marked.
	 */
	private List<String> getLabels(List<InfraredSpectrumPeak> peaks) {

		List<String> labels = new ArrayList<>(peaks.size());
		for(InfraredSpectrumPeak peak : peaks) {
			labels.add(TargetSupport.getBestTargetLibraryField(peak));
		}

		return labels;
	}

	private int getLabelOffset() {

		return preferenceStore.getInt(PreferenceSupplier.P_CHROMATOGRAM_PEAK_LABEL_SYMBOL_SIZE) + LABEL_GAP;
	}

	private ISeriesData getSeriesDataProcessed(ISpectrumVSD spectrumVSD, String id) {

		double[] xSeries;
		double[] ySeries;

		if(spectrumVSD != null) {
			Ordinate ordinate = getOrdinate();
			int size = spectrumVSD.getScanVSD().getProcessedSignals().size();
			xSeries = new double[size];
			ySeries = new double[size];
			int index = 0;
			for(ISignalVSD scanSignal : spectrumVSD.getScanVSD().getProcessedSignals()) {
				xSeries[index] = scanSignal.getWavenumber();
				ySeries[index] = ordinate.getValue(scanSignal);
				index++;
			}
		} else {
			xSeries = new double[0];
			ySeries = new double[0];
		}

		return new SeriesData(xSeries, ySeries, id);
	}

	private ISeriesData getSeriesData(ISpectrumVSD spectrumVSD, String id, boolean raw) {

		double[] ySeries;

		if(spectrumVSD != null) {
			if(raw) {
				ySeries = spectrumVSD.getScanVSD().getRawSignals().clone();
			} else {
				ySeries = spectrumVSD.getScanVSD().getBackgroundSignals().clone();
			}
		} else {
			ySeries = new double[0];
		}

		return new SeriesData(ySeries, id);
	}

	private void createControl() {

		setLayout(new FillLayout());

		Composite composite = new Composite(this, SWT.NONE);
		composite.setLayout(new GridLayout(1, true));

		createToolbarMain(composite);
		createScanChart(composite);
	}

	private void createToolbarMain(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		composite.setLayoutData(gridData);
		composite.setLayout(new GridLayout(8, false));

		createDataInfoLabel(composite);
		createTransmittanceAbsorbanceButton(composite);
		buttonRawProcessed = createRawProcessedButton(composite);
		createToggleChartSeriesLegendButton(composite);
		createToggleLegendMarkerButton(composite);
		createToggleRangeSelectorButton(composite);
		createResetButton(composite);
		createSettingsButton(composite);
	}

	private void createDataInfoLabel(Composite parent) {

		labelDataInfo = new Label(parent, SWT.NONE);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.grabExcessHorizontalSpace = true;
		labelDataInfo.setLayoutData(gridData);
	}

	private void createTransmittanceAbsorbanceButton(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Toggle the transmittance/absorbance mode.");
		button.setImage(ApplicationImageFactory.getInstance().getImage(getTransmittanceAbsorbanceImage(), IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				showAbsorbance = !showAbsorbance;
				button.setImage(ApplicationImageFactory.getInstance().getImage(getTransmittanceAbsorbanceImage(), IApplicationImageProvider.SIZE_16x16));
				updateChart();
			}
		});
	}

	private String getTransmittanceAbsorbanceImage() {

		return showAbsorbance ? IApplicationImage.IMAGE_SCAN_VSD_INVERTED : IApplicationImage.IMAGE_SCAN_VSD;
	}

	private Button createRawProcessedButton(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Toggle the raw/processed mode.");
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_SCAN_VSD_RAW, IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				showRawData = !showRawData;
				updateChart();
			}
		});

		return button;
	}

	private void createToggleChartSeriesLegendButton(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Toggle the chart series legend.");
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_TAG, IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				chartVSD.toggleSeriesLegendVisibility();
			}
		});
	}

	private void createToggleLegendMarkerButton(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Toggle the chart legend marker.");
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_CHART_LEGEND_MARKER, IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				chartVSD.togglePositionLegendVisibility();
				chartVSD.redraw();
			}
		});
	}

	private void createToggleRangeSelectorButton(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Toggle the chart range selector.");
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_CHART_RANGE_SELECTOR, IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				chartVSD.toggleRangeSelectorVisibility();
			}
		});
	}

	private void createResetButton(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Reset the scan");
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_RESET, IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				reset();
			}
		});
	}

	private void createSettingsButton(Composite parent) {

		createSettingsButton(parent, Arrays.asList(PreferencePageChromatogram.class, PreferencePageSystem.class), _ -> applySettings());
	}

	/*
	 * The space for the labels depends on the font and on the size of the chart, hence it is calculated again.
	 */
	private void applySettings() {

		updateChart();
	}

	private void reset() {

		updateChart();
	}

	private void createScanChart(Composite parent) {

		chartVSD = new ChartVSD(parent, SWT.NONE, showAbsorbance);
		chartVSD.setLayoutData(new GridData(GridData.FILL_BOTH));
		/*
		 * Chart Settings
		 */
		IChartSettings chartSettings = chartVSD.getChartSettings();
		chartSettings.setCreateMenu(true);
		chartSettings.setEnableRangeSelector(true);
		chartSettings.setShowRangeSelectorInitially(false);

		chartVSD.applySettings(chartSettings);
		peakLabelMarker = new PeakLabelMarker(chartVSD.getBaseChart());
	}
}
