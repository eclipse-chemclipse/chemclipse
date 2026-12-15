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
package org.eclipse.chemclipse.vsd.identifier.bands.ui.internal.provider;

import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.identifier.bands.ui.swt.BandsListUI;
import org.eclipse.chemclipse.vsd.identifier.bands.util.BandListUtil;
import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.jface.viewers.EditingSupport;
import org.eclipse.jface.viewers.TextCellEditor;

public class BandsEditingSupport extends EditingSupport {

	private final CellEditor cellEditor;
	private final BandsListUI tableViewer;
	private final String column;

	public BandsEditingSupport(BandsListUI tableViewer, String column) {

		super(tableViewer);
		this.column = column;
		this.cellEditor = new TextCellEditor(tableViewer.getTable());
		this.tableViewer = tableViewer;
	}

	@Override
	protected CellEditor getCellEditor(Object element) {

		return cellEditor;
	}

	@Override
	protected boolean canEdit(Object element) {

		return tableViewer.isEditEnabled();
	}

	@Override
	protected Object getValue(Object element) {

		if(element instanceof Band band) {
			switch(column) {
				case BandsLabelProvider.START:
					return BandListUtil.format(band.getStart());
				case BandsLabelProvider.STOP:
					return BandListUtil.format(band.getStop());
				case BandsLabelProvider.LABEL:
					return band.getLabel();
				default:
					break;
			}
		}

		return "";
	}

	/*
	 * Values that are not valid are dismissed.
	 */
	@Override
	protected void setValue(Object element, Object value) {

		if(element instanceof Band band && value instanceof String text) {
			switch(column) {
				case BandsLabelProvider.START:
					if(BandListUtil.isNumber(text)) {
						band.setStart(Double.parseDouble(text.trim()));
					}
					break;
				case BandsLabelProvider.STOP:
					if(BandListUtil.isNumber(text)) {
						band.setStop(Double.parseDouble(text.trim()));
					}
					break;
				case BandsLabelProvider.LABEL:
					if(BandListUtil.isValidLabel(text)) {
						band.setLabel(text);
					}
					break;
				default:
					break;
			}
			tableViewer.updateContent();
		}
	}
}
