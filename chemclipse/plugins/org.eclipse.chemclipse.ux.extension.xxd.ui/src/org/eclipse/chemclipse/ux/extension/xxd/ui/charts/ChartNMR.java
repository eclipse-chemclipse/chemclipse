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
 * Christoph Läubrich - add static helper method
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.charts;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collection;
import java.util.Locale;
import java.util.function.Supplier;

import org.eclipse.chemclipse.converter.core.IConverterSupport;
import org.eclipse.chemclipse.converter.scan.IScanConverterSupport;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.core.IComplexSignalMeasurement;
import org.eclipse.chemclipse.model.core.ISignal;
import org.eclipse.chemclipse.nmr.converter.core.ScanConverterNMR;
import org.eclipse.chemclipse.processing.converter.ISupplier;
import org.eclipse.chemclipse.processing.core.ICategories;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.processing.core.ProcessingInfo;
import org.eclipse.chemclipse.processing.ui.support.ProcessingInfoPartSupport;
import org.eclipse.chemclipse.rcp.ui.icons.core.ApplicationImageFactory;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImage;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImageProvider;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.jface.dialogs.ProgressMonitorDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swtchart.IAxis.Position;
import org.eclipse.swtchart.LineStyle;
import org.eclipse.swtchart.extensions.axisconverter.PassThroughConverter;
import org.eclipse.swtchart.extensions.axisconverter.PercentageConverter;
import org.eclipse.swtchart.extensions.core.IAxisScaleConverter;
import org.eclipse.swtchart.extensions.core.IChartSettings;
import org.eclipse.swtchart.extensions.core.IPrimaryAxisSettings;
import org.eclipse.swtchart.extensions.core.ISecondaryAxisSettings;
import org.eclipse.swtchart.extensions.core.ISeriesData;
import org.eclipse.swtchart.extensions.core.ScrollableChart;
import org.eclipse.swtchart.extensions.core.SecondaryAxisSettings;
import org.eclipse.swtchart.extensions.core.SeriesData;
import org.eclipse.swtchart.extensions.linecharts.LineChart;
import org.eclipse.swtchart.extensions.menu.IChartMenuEntry;

public class ChartNMR extends LineChart {

	private static final Logger logger = Logger.getLogger(ChartNMR.class);

	private static final boolean PROCESSED_AXIS_REVERSED = true;
	private IAxisScaleConverter ppmconverter;

	public ChartNMR(Composite parent, int style) {

		this(parent, style, null);
	}

	public ChartNMR(Composite parent, int style, Supplier<IComplexSignalMeasurement<?>> measurementSupplier) {

		super(parent, style);
		initialize();
		if(measurementSupplier != null) {
			IChartSettings settings = getChartSettings();
			IScanConverterSupport converterSupport = ScanConverterNMR.getScanConverterSupport();
			Collection<ISupplier> exportSupplier = converterSupport.getSupplier(IConverterSupport.EXPORT_SUPPLIER);
			for(ISupplier supplier : exportSupplier) {
				settings.addMenuEntry(new IChartMenuEntry() {

					@Override
					public String getName() {

						return supplier.getFilterName();
					}

					@Override
					public String getCategory() {

						return ICategories.EXPORT;
					}

					@Override
					public Image getIcon() {

						return ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_EXPORT, IApplicationImageProvider.SIZE_16x16);
					}

					@Override
					public void execute(Shell shell, ScrollableChart scrollableChart) {

						FileDialog fileDialog = new FileDialog(shell, SWT.SAVE);
						fileDialog.setText("NMR Export");
						fileDialog.setFilterExtensions("*" + supplier.getFileExtension());
						fileDialog.setFilterNames(supplier.getFilterName());
						String pathname = fileDialog.open();
						if(pathname != null) {
							File file = new File(pathname);
							ProgressMonitorDialog dialog = new ProgressMonitorDialog(shell);
							try {
								dialog.run(true, true, monitor -> {

									IProcessingInfo<?> export = ScanConverterNMR.export(file, measurementSupplier.get(), supplier.getId(), monitor);
									ProcessingInfoPartSupport.getInstance().update(export);
								});
							} catch(InvocationTargetException e) {
								IProcessingInfo<?> processingInfo = new ProcessingInfo<>();
								processingInfo.addErrorMessage("NMR Export", "Export failed");
								logger.error(e.getCause());
								ProcessingInfoPartSupport.getInstance().update(processingInfo);
							} catch(InterruptedException e) {
								Thread.currentThread().interrupt();
							}
						}
					}
				});
			}
		}
	}

	public void modifyChart(boolean rawData) {

		if(rawData) {
			modifyRaw();
		} else {
			modifyProcessed();
		}
	}

	public void setPPMconverter(IAxisScaleConverter ppmconverter) {

		this.ppmconverter = ppmconverter;
	}

	private void initialize() {

		modifyProcessed();
	}

	private void modifyRaw() {

		IChartSettings chartSettings = getChartSettings();
		chartSettings.setCreateMenu(true);
		chartSettings.setOrientation(SWT.HORIZONTAL);
		chartSettings.setHorizontalSliderVisible(true);
		chartSettings.setVerticalSliderVisible(false);
		chartSettings.getRangeRestriction().setZeroX(false);
		chartSettings.getRangeRestriction().setZeroY(false);

		setPrimaryAxisSetRaw(chartSettings);
		addSecondaryAxisSetRaw(chartSettings);
		applySettings(chartSettings);
	}

	private void setPrimaryAxisSetRaw(IChartSettings chartSettings) {

		IPrimaryAxisSettings primaryAxisSettingsX = chartSettings.getPrimaryAxisSettingsX();
		primaryAxisSettingsX.setTitle("scan");
		primaryAxisSettingsX.setDecimalFormat(new DecimalFormat(("0.0##"), new DecimalFormatSymbols(Locale.ENGLISH)));
		primaryAxisSettingsX.setPosition(Position.Primary);
		primaryAxisSettingsX.setVisible(false);
		primaryAxisSettingsX.setReversed(false);
		ChartSupport.themeAxisColors(primaryAxisSettingsX, ChartNMR.class.getName() + ".AxisX");

		IPrimaryAxisSettings primaryAxisSettingsY = chartSettings.getPrimaryAxisSettingsY();
		primaryAxisSettingsY.setTitle(ExtensionMessages.intensity);
		primaryAxisSettingsY.setDecimalFormat(new DecimalFormat(("0.0#E0"), new DecimalFormatSymbols(Locale.ENGLISH)));
		ChartSupport.themeAxisColors(primaryAxisSettingsY, ChartNMR.class.getName() + ".AxisY");
	}

	private void addSecondaryAxisSetRaw(IChartSettings chartSettings) {

		deleteSecondaryAxes(chartSettings);
		/*
		 * X
		 */
		ISecondaryAxisSettings secondaryAxisSettingsX1 = new SecondaryAxisSettings("t1 (sec)", new PassThroughConverter());
		secondaryAxisSettingsX1.setPosition(Position.Primary);
		secondaryAxisSettingsX1.setDecimalFormat(new DecimalFormat(("0.000"), new DecimalFormatSymbols(Locale.ENGLISH)));
		ChartSupport.themeAxisColors(secondaryAxisSettingsX1, ChartNMR.class.getName() + ".AxisSecondaryX");
		chartSettings.getSecondaryAxisSettingsListX().add(secondaryAxisSettingsX1);
		/*
		 * Y
		 */
		ISecondaryAxisSettings secondaryAxisSettingsY = new SecondaryAxisSettings("Relative Intensity [%]", new PercentageConverter(SWT.VERTICAL, true));
		secondaryAxisSettingsY.setPosition(Position.Secondary);
		secondaryAxisSettingsY.setDecimalFormat(new DecimalFormat(("0.00"), new DecimalFormatSymbols(Locale.ENGLISH)));
		ChartSupport.themeAxisColors(secondaryAxisSettingsY, ChartNMR.class.getName() + ".AxisRelativeY");
		chartSettings.getSecondaryAxisSettingsListY().add(secondaryAxisSettingsY);
	}

	private void modifyProcessed() {

		/*
		 * Chart Settings
		 */
		IChartSettings chartSettings = getChartSettings();
		chartSettings.setOrientation(SWT.HORIZONTAL);
		chartSettings.setHorizontalSliderVisible(true);
		chartSettings.setVerticalSliderVisible(false);
		chartSettings.getRangeRestriction().setZeroX(false);
		chartSettings.getRangeRestriction().setZeroY(false);

		setPrimaryAxisSetProcessed(chartSettings);
		addSecondaryAxisSetProcessed(chartSettings);
		applySettings(chartSettings);
	}

	private void setPrimaryAxisSetProcessed(IChartSettings chartSettings) {

		IPrimaryAxisSettings primaryAxisSettingsX = chartSettings.getPrimaryAxisSettingsX();
		primaryAxisSettingsX.setTitle("Frequency [Hz]");
		primaryAxisSettingsX.setDecimalFormat(new DecimalFormat(("0.0##"), new DecimalFormatSymbols(Locale.ENGLISH)));
		primaryAxisSettingsX.setVisible(true);
		primaryAxisSettingsX.setReversed(PROCESSED_AXIS_REVERSED);
		if(ppmconverter == null) {
			primaryAxisSettingsX.setPosition(Position.Primary);
			primaryAxisSettingsX.setGridLineStyle(LineStyle.DASH);
		} else {
			primaryAxisSettingsX.setPosition(Position.Secondary);
			primaryAxisSettingsX.setGridLineStyle(LineStyle.NONE);
		}
		primaryAxisSettingsX.setExtraSpaceTitle(10);
		ChartSupport.themeAxisColors(primaryAxisSettingsX, ChartNMR.class.getName() + ".AxisX");

		IPrimaryAxisSettings primaryAxisSettingsY = chartSettings.getPrimaryAxisSettingsY();
		primaryAxisSettingsY.setTitle(ExtensionMessages.intensity);
		primaryAxisSettingsY.setDecimalFormat(new DecimalFormat(("0.0#E0"), new DecimalFormatSymbols(Locale.ENGLISH)));
		primaryAxisSettingsY.setGridLineStyle(LineStyle.NONE);
		ChartSupport.themeAxisColors(primaryAxisSettingsY, ChartNMR.class.getName() + ".AxisY");
	}

	private void addSecondaryAxisSetProcessed(IChartSettings chartSettings) {

		deleteSecondaryAxes(chartSettings);
		if(ppmconverter != null) {
			ISecondaryAxisSettings secondaryAxisSettingsX1 = new SecondaryAxisSettings("ppm", ppmconverter);
			secondaryAxisSettingsX1.setPosition(Position.Primary);
			secondaryAxisSettingsX1.setDecimalFormat(new DecimalFormat(("0.0##"), new DecimalFormatSymbols(Locale.ENGLISH)));
			secondaryAxisSettingsX1.setVisible(true);
			secondaryAxisSettingsX1.setReversed(PROCESSED_AXIS_REVERSED);
			secondaryAxisSettingsX1.setExtraSpaceTitle(10);
			ChartSupport.themeAxisColors(secondaryAxisSettingsX1, ChartNMR.class.getName() + ".AxisSecondaryX");
			chartSettings.getSecondaryAxisSettingsListX().add(secondaryAxisSettingsX1);
		}
		/*
		 * Y
		 */
		ISecondaryAxisSettings secondaryAxisSettingsY = new SecondaryAxisSettings("Relative Intensity [%]", new PercentageConverter(SWT.VERTICAL, true));
		secondaryAxisSettingsY.setPosition(Position.Secondary);
		secondaryAxisSettingsY.setDecimalFormat(new DecimalFormat(("0.00"), new DecimalFormatSymbols(Locale.ENGLISH)));
		ChartSupport.themeAxisColors(secondaryAxisSettingsY, ChartNMR.class.getName() + ".AxisRelativeY");
		chartSettings.getSecondaryAxisSettingsListY().add(secondaryAxisSettingsY);
	}

	private void deleteSecondaryAxes(IChartSettings chartSettings) {

		chartSettings.getSecondaryAxisSettingsListX().clear();
		chartSettings.getSecondaryAxisSettingsListY().clear();
	}

	public static ISeriesData createSignalSeries(String id, Collection<? extends ISignal> signals) {

		return createSignalSeries(id, signals, 0.0d, 0.0d);
	}

	public static ISeriesData createSignalSeries(String id, Collection<? extends ISignal> signals, double yOffset, double xOffset) {

		int size = signals.size();
		double[] xSeries = new double[size];
		double[] ySeries = new double[size];
		int index = 0;
		for(ISignal signal : signals) {
			xSeries[index] = signal.getX() + xOffset;
			ySeries[index] = signal.getY() + yOffset;
			index++;
		}
		return new SeriesData(xSeries, ySeries, id);
	}
}
