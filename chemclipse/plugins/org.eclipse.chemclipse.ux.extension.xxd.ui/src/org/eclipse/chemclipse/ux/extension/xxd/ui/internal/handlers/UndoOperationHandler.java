/*******************************************************************************
 * Copyright (c) 2008, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Matthias Mailänder - reimplemented using Eclipse API
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.internal.handlers;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.progress.core.InfoType;
import org.eclipse.chemclipse.progress.core.StatusLineLogger;
import org.eclipse.chemclipse.rcp.app.undo.UndoContextFactory;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.commands.operations.IOperationHistory;
import org.eclipse.core.commands.operations.IOperationHistoryListener;
import org.eclipse.core.commands.operations.IUndoContext;
import org.eclipse.core.commands.operations.IUndoableOperation;
import org.eclipse.core.commands.operations.OperationHistoryEvent;
import org.eclipse.core.commands.operations.OperationHistoryFactory;
import org.eclipse.e4.core.di.annotations.CanExecute;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.e4.core.services.events.IEventBroker;
import org.eclipse.e4.ui.services.IServiceConstants;
import org.eclipse.e4.ui.workbench.UIEvents;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.graphics.Cursor;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.handlers.HandlerUtil;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Undos the last data operation. The e4 annotations serve the toolbar item
 * from fragment.e4xmi, the {@link AbstractHandler} methods serve the platform
 * command org.eclipse.ui.edit.undo from plugin.xml, which carries the key
 * binding of each operating system.
 */
public class UndoOperationHandler extends AbstractHandler {

	private static final Logger logger = Logger.getLogger(UndoOperationHandler.class);
	private static final String TOOL_ITEM_ID = "org.eclipse.chemclipse.ux.extension.xxd.ui.handledtoolitem.undo";

	@Inject
	private IEventBroker eventBroker;

	private final IOperationHistoryListener operationHistoryListener = this::historyNotification;

	/**
	 * Only called for the instance created from fragment.e4xmi, so the toolbar
	 * item is refreshed once whenever the history changes.
	 */
	@PostConstruct
	public void postConstruct() {

		OperationHistoryFactory.getOperationHistory().addOperationHistoryListener(operationHistoryListener);
	}

	@PreDestroy
	public void preDestroy() {

		OperationHistoryFactory.getOperationHistory().removeOperationHistoryListener(operationHistoryListener);
	}

	@CanExecute
	boolean canExecute() {

		return OperationHistoryFactory.getOperationHistory().canUndo(UndoContextFactory.getUndoContext());
	}

	@Execute
	public void execute(final @Named(IServiceConstants.ACTIVE_SHELL) Shell shell) {

		undo(shell);
	}

	@Override
	public boolean isEnabled() {

		return canExecute();
	}

	/**
	 * A focused text field keeps its own undo, so the key stroke is left to the
	 * widget.
	 */
	@Override
	public boolean isHandled() {

		Display display = Display.getCurrent();
		if(display == null) {
			return true;
		}
		Control control = display.getFocusControl();
		return !(control instanceof Text || control instanceof StyledText || control instanceof Combo || control instanceof CCombo || control instanceof Spinner);
	}

	@Override
	public Object execute(ExecutionEvent event) {

		undo(HandlerUtil.getActiveShell(event));
		return null;
	}

	private void historyNotification(OperationHistoryEvent event) {

		int type = event.getEventType();
		if(type == OperationHistoryEvent.ABOUT_TO_EXECUTE || type == OperationHistoryEvent.ABOUT_TO_UNDO || type == OperationHistoryEvent.ABOUT_TO_REDO) {
			return;
		}
		IUndoableOperation operation = event.getOperation();
		if(eventBroker != null && operation != null && operation.hasContext(UndoContextFactory.getUndoContext())) {
			eventBroker.post(UIEvents.REQUEST_ENABLEMENT_UPDATE_TOPIC, TOOL_ITEM_ID);
		}
	}

	private void undo(Shell shell) {

		Cursor cursor = shell != null ? shell.getCursor() : null;
		try {
			if(shell != null) {
				shell.setCursor(shell.getDisplay().getSystemCursor(SWT.CURSOR_WAIT));
			}
			IOperationHistory operationHistory = OperationHistoryFactory.getOperationHistory();
			IUndoContext undoContext = UndoContextFactory.getUndoContext();
			operationHistory.undo(undoContext, null, null);
			StatusLineLogger.setInfo(InfoType.MESSAGE, ExtensionMessages.undoOperationFinished);
		} catch(ExecutionException e) {
			logger.warn(e);
			StatusLineLogger.setInfo(InfoType.ERROR_MESSAGE, ExtensionMessages.undoOperationFailed);
		} finally {
			if(shell != null && !shell.isDisposed()) {
				shell.setCursor(cursor);
			}
		}
	}
}
