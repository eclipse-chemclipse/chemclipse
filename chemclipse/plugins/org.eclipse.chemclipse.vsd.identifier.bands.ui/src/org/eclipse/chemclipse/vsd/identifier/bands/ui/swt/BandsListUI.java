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
package org.eclipse.chemclipse.vsd.identifier.bands.ui.swt;

import org.eclipse.chemclipse.support.ui.provider.ListContentProvider;
import org.eclipse.chemclipse.support.ui.swt.ExtendedTableViewer;
import org.eclipse.chemclipse.vsd.identifier.bands.ui.internal.provider.BandsComparator;
import org.eclipse.chemclipse.vsd.identifier.bands.ui.internal.provider.BandsEditingSupport;
import org.eclipse.chemclipse.vsd.identifier.bands.ui.internal.provider.BandsLabelProvider;
import org.eclipse.jface.viewers.TableViewerColumn;
import org.eclipse.swt.widgets.Composite;

public class BandsListUI extends ExtendedTableViewer {

	private Runnable updateListener;

	public BandsListUI(Composite parent, int style) {

		super(parent, style);
		createColumns();
	}

	/**
	 * The listener is informed when a band has been edited in the table.
	 */
	public void setUpdateListener(Runnable updateListener) {

		this.updateListener = updateListener;
	}

	public void updateContent() {

		refresh();
		if(updateListener != null) {
			updateListener.run();
		}
	}

	private void createColumns() {

		createColumns(BandsLabelProvider.TITLES, BandsLabelProvider.BOUNDS);
		setLabelProvider(new BandsLabelProvider());
		setContentProvider(new ListContentProvider());
		setComparator(new BandsComparator());

		for(TableViewerColumn tableViewerColumn : getTableViewerColumns()) {
			tableViewerColumn.setEditingSupport(new BandsEditingSupport(this, tableViewerColumn.getColumn().getText()));
		}
	}
}
