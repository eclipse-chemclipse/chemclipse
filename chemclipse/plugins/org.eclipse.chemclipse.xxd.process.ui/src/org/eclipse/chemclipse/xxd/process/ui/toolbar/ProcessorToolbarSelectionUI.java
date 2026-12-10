/*******************************************************************************
 * Copyright (c) 2019, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Christoph Läubrich - initial API and implementation
 * Philip Wenig - support for sorting / icons
 *******************************************************************************/
package org.eclipse.chemclipse.xxd.process.ui.toolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.chemclipse.rcp.ui.icons.core.ApplicationImageFactory;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImage;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImageProvider;
import org.eclipse.chemclipse.xxd.process.ui.l10n.ProcessMessages;
import org.eclipse.chemclipse.xxd.process.ui.support.ProcessorSupport;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyAdapter;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

public class ProcessorToolbarSelectionUI extends Composite {

	private Text textSearch;
	private ProcessSupplierListUI processorListAvailable;
	private ProcessSupplierListUI processorListActive;

	private List<Processor> processors = new ArrayList<>();

	public ProcessorToolbarSelectionUI(Composite parent, int style) {

		super(parent, style);
		createControl();
	}

	public List<Processor> getProcessors() {

		return Collections.unmodifiableList(processors);
	}

	public void setInput(List<Processor> processors) {

		this.processors.clear();
		if(processors != null) {
			this.processors.addAll(processors);
		}
		/*
		 * Backward compatibility (sort by default)
		 */
		updateProcessorLists(true);
	}

	private void createControl() {

		setLayout(new GridLayout(3, false));

		createToolbarTop(this);
		createListSection(this);
		createToolbarBottom(this);
	}

	private void createToolbarTop(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.horizontalSpan = 3;
		composite.setLayoutData(gridData);
		composite.setLayout(new GridLayout(2, false));

		textSearch = createTextSearch(composite);
		createButtonSearch(composite);
	}

	private Text createTextSearch(Composite parent) {

		Text text = new Text(parent, SWT.BORDER | SWT.SEARCH | SWT.ICON_CANCEL | SWT.ICON_SEARCH);
		text.setToolTipText(ProcessMessages.searchAvailableProcessorItems);
		text.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		/*
		 * Listen to search key event.
		 */
		text.addKeyListener(new KeyAdapter() {

			@Override
			public void keyReleased(KeyEvent e) {

				runSearch();
			}
		});
		/*
		 * Prevent that the dialog is closed on enter search.
		 */
		text.addTraverseListener(e -> {
			if(e.detail == SWT.TRAVERSE_RETURN) {
				e.doit = false;
			}
		});
		/*
		 * Click on the icons.
		 */
		text.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetDefaultSelected(SelectionEvent e) {

				if(e.detail == SWT.ICON_CANCEL) {
					text.setText(""); //$NON-NLS-1$
					runSearch();
				} else if(e.detail == SWT.ICON_SEARCH) {
					runSearch();
				}
			}
		});

		return text;
	}

	private Button createButtonSearch(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_SEARCH, IApplicationImageProvider.SIZE_16x16));

		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				runSearch();
			}
		});

		return button;
	}

	private void createListSection(Composite parent) {

		processorListAvailable = createProcessSupplierListUI(parent, true);
		createToolbarSelect(parent);
		processorListActive = createProcessSupplierListUI(parent, false);
	}

	private ProcessSupplierListUI createProcessSupplierListUI(Composite parent, boolean enableSorting) {

		ProcessSupplierListUI processSupplierListUI = new ProcessSupplierListUI(parent, SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL | SWT.FULL_SELECTION | SWT.MULTI);
		GridData gridData = new GridData(GridData.FILL_BOTH);
		gridData.heightHint = 300;
		gridData.widthHint = 100;
		processSupplierListUI.enableSorting(enableSorting);
		Table table = processSupplierListUI.getTable();
		table.setLayoutData(gridData);

		table.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseDoubleClick(MouseEvent e) {

				Object object = processSupplierListUI.getStructuredSelection().getFirstElement();
				if(object instanceof Processor processor) {
					processor.setActive(!processor.isActive());
					if(processor.isActive()) {
						processor.setIndex(Processor.INDEX_MAX);
					} else {
						processor.setIndex(Processor.INDEX_NONE);
					}
					/*
					 * Update indices, elements have been added/removed.
					 */
					updateProcessorLists(true);
				}
			}
		});

		return processSupplierListUI;
	}

	private void createToolbarSelect(Composite parent) {

		ToolBar toolBar = new ToolBar(parent, SWT.VERTICAL | SWT.FLAT);

		createToolItemAdd(toolBar);
		createToolItemRemove(toolBar);
	}

	private void createToolItemAdd(ToolBar toolBar) {

		ToolItem toolItem = new ToolItem(toolBar, SWT.PUSH);
		toolItem.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_ARROW_FORWARD, IApplicationImageProvider.SIZE_16x16));

		toolItem.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				/*
				 * Update indices, elements have been added/removed.
				 */
				modifySelectedProcessors(processorListAvailable, true);
				updateProcessorLists(true);
			}
		});
	}

	private void createToolItemRemove(ToolBar toolBar) {

		ToolItem toolItem = new ToolItem(toolBar, SWT.PUSH);
		toolItem.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_ARROW_BACKWARD, IApplicationImageProvider.SIZE_16x16));

		toolItem.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				/*
				 * Update indices, elements have been added/removed.
				 */
				modifySelectedProcessors(processorListActive, false);
				updateProcessorLists(true);
			}
		});
	}

	private void modifySelectedProcessors(ProcessSupplierListUI listUI, boolean show) {

		for(Object object : listUI.getStructuredSelection().toArray()) {
			if(object instanceof Processor processor) {
				processor.setActive(show);
				if(processor.isActive()) {
					processor.setIndex(Processor.INDEX_MAX);
				} else {
					processor.setIndex(Processor.INDEX_NONE);
				}
			}
		}
	}

	private void createToolbarBottom(Composite parent) {

		ToolBar toolBar = new ToolBar(parent, SWT.HORIZONTAL | SWT.FLAT);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.horizontalSpan = 3;
		gridData.horizontalAlignment = SWT.END;
		toolBar.setLayoutData(gridData);

		createToolItemImage(toolBar);
		createToolItemMoveUp(toolBar);
		createToolItemMoveDown(toolBar);
	}

	private void createToolItemImage(ToolBar toolBar) {

		ToolItem toolItem = new ToolItem(toolBar, SWT.PUSH);
		toolItem.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_BITMAP_DOCUMENT, IApplicationImageProvider.SIZE_16x16));

		toolItem.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				Object[] objects = processorListActive.getStructuredSelection().toArray();
				if(objects.length > 0) {
					ImageDialog imageDialog = new ImageDialog(e.display.getActiveShell());
					if(imageDialog.open() == Window.OK) {
						String imageFileName = imageDialog.getImageFileName();
						if(imageFileName != null) {
							for(Object object : objects) {
								if(object instanceof Processor processor) {
									processor.setImageFileName(imageFileName);
								}
							}
							/*
							 * No need to update the indices, only image changed
							 */
							updateProcessorLists(false);
						}
					}
				}
			}
		});
	}

	private void createToolItemMoveUp(ToolBar toolBar) {

		ToolItem toolItem = new ToolItem(toolBar, SWT.PUSH);
		toolItem.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_ARROW_UP_2, IApplicationImageProvider.SIZE_16x16));

		toolItem.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				/*
				 * The indices are already updated by switch operation
				 */
				switchProcessor(true);
				updateProcessorLists(false);
			}
		});
	}

	private void createToolItemMoveDown(ToolBar toolBar) {

		ToolItem toolItem = new ToolItem(toolBar, SWT.PUSH);
		toolItem.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_ARROW_DOWN_2, IApplicationImageProvider.SIZE_16x16));

		toolItem.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				/*
				 * The indices are already updated by switch operation
				 */
				switchProcessor(false);
				updateProcessorLists(false);
			}
		});
	}

	private void switchProcessor(boolean moveUp) {

		List<Processor> processorsSelected = new ArrayList<>();
		for(Object object : processorListActive.getStructuredSelection().toArray()) {
			if(object instanceof Processor processor) {
				processorsSelected.add(processor);
			}
		}
		ProcessorSupport.switchProcessors(processors, processorsSelected, moveUp);
	}

	private void runSearch() {

		String searchText = textSearch.getText().trim();
		processorListAvailable.setSearchText(searchText, false);
	}

	private void updateProcessorLists(boolean updateIndex) {

		if(processors != null) {
			processorListAvailable.setInput(ProcessorSupport.filterProcessors(processors, false, updateIndex));
			processorListActive.setInput(ProcessorSupport.filterProcessors(processors, true, updateIndex));
		} else {
			processorListAvailable.setInput(null);
			processorListActive.setInput(null);
		}
	}
}