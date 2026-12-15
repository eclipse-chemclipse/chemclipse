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
package org.eclipse.chemclipse.ux.extension.xxd.ui.internal.listener;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.eclipse.chemclipse.ux.extension.ui.charts.TargetReferenceLabelMarker;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.graphics.Transform;
import org.eclipse.swt.widgets.Scrollable;
import org.eclipse.swtchart.ICustomPaintListener;
import org.eclipse.swtchart.IPlotArea;
import org.eclipse.swtchart.ISeries;
import org.eclipse.swtchart.extensions.core.BaseChart;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.themes.ITheme;

/**
 * Draws a vertical label at each point of a series, either above or below the point.
 * The color and the font are those of the peak labels in the chromatogram.
 */
public class PeakLabelMarker implements ICustomPaintListener {

	private static final String COLOR = TargetReferenceLabelMarker.class.getName() + ".ActiveColor";
	private static final String FONT = TargetReferenceLabelMarker.class.getName() + ".Peak.Font";

	/*
	 * The distance of a label to the border of the plot.
	 */
	private static final int MARGIN = 4;

	private final BaseChart baseChart;

	private String seriesId = null;
	private List<String> labels = new ArrayList<>();
	private boolean below = false;
	private int offset = 0;

	public PeakLabelMarker(BaseChart baseChart) {

		this.baseChart = baseChart;
	}

	/**
	 * Sets the labels of the series, one for each point.
	 *
	 * @param below
	 *            draws the labels below the points instead of above
	 * @param offset
	 *            the distance to the point in pixels
	 */
	public void setLabels(String seriesId, List<String> labels, boolean below, int offset) {

		this.seriesId = seriesId;
		this.labels = new ArrayList<>(labels);
		this.below = below;
		this.offset = offset;
	}

	public void clear() {

		seriesId = null;
		labels.clear();
	}

	/**
	 * Returns the share of the plot height that is needed to draw the longest of the labels next to its point.
	 * It is 0 if there is no label or if the plot has no size yet.
	 *
	 * @param offset
	 *            the distance to the point in pixels
	 */
	public double getLabelShare(Collection<String> labels, int offset) {

		IPlotArea plotArea = baseChart.getPlotArea();
		Rectangle rectangle = plotArea instanceof Scrollable scrollable ? scrollable.getClientArea() : plotArea.getBounds();
		if(rectangle.height <= 0) {
			return 0.0d;
		}

		int length = 0;
		GC gc = new GC(baseChart);
		try {
			applyTheme(gc);
			for(String label : labels) {
				length = Math.max(length, gc.textExtent(label).x);
			}
		} finally {
			gc.dispose();
		}

		return length > 0 ? (length + offset + MARGIN) / (double)rectangle.height : 0.0d;
	}

	@Override
	public void paintControl(PaintEvent e) {

		if(seriesId == null || labels.isEmpty() || baseChart.isBufferActive()) {
			return;
		}

		ISeries<?> series = baseChart.getSeriesSet().getSeries(seriesId);
		if(series == null || !series.isVisible()) {
			return;
		}

		IPlotArea plotArea = baseChart.getPlotArea();
		Rectangle rectangle = plotArea instanceof Scrollable scrollable ? scrollable.getClientArea() : plotArea.getBounds();
		int size = Math.min(labels.size(), series.getXSeries().length);

		GC gc = e.gc;
		Font oldFont = gc.getFont();
		Color oldForeground = gc.getForeground();
		Transform oldTransform = new Transform(gc.getDevice());
		gc.getTransform(oldTransform);
		float[] elements = new float[6];
		oldTransform.getElements(elements);
		Transform transform = new Transform(gc.getDevice());

		try {
			applyTheme(gc);
			for(int i = 0; i < size; i++) {
				Point point = series.getPixelCoordinates(i);
				if(!rectangle.contains(point)) {
					continue;
				}
				/*
				 * The text is rotated counterclockwise, hence it is
				 * read from bottom to top and starts at the lower end.
				 */
				String label = labels.get(i);
				Point extent = gc.textExtent(label);
				int y = below ? point.y + offset + extent.x : point.y - offset;
				transform.setElements(elements[0], elements[1], elements[2], elements[3], elements[4], elements[5]);
				transform.translate(point.x, y);
				transform.rotate(-90);
				gc.setTransform(transform);
				gc.drawText(label, 0, -extent.y / 2, true);
			}
		} finally {
			gc.setTransform(oldTransform);
			gc.setFont(oldFont);
			gc.setForeground(oldForeground);
			transform.dispose();
			oldTransform.dispose();
		}
	}

	private void applyTheme(GC gc) {

		Color color = null;
		Font font = null;
		if(PlatformUI.isWorkbenchRunning()) {
			ITheme theme = PlatformUI.getWorkbench().getThemeManager().getCurrentTheme();
			color = theme.getColorRegistry().get(COLOR);
			font = theme.getFontRegistry().get(FONT);
		}

		gc.setForeground(color != null ? color : gc.getDevice().getSystemColor(SWT.COLOR_BLACK));
		if(font != null) {
			gc.setFont(font);
		}
	}
}
