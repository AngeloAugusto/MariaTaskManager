package pt.axxiv.mariataskswebapp.controllers;

import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.select.SelectorComposer;
import org.zkoss.zk.ui.select.annotation.Listen;
import org.zkoss.zk.ui.select.annotation.Wire;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Textbox;
import org.zkoss.zul.Vlayout;
import org.zkoss.zul.Window;
import pt.axxiv.mariatasks.connection.dao.UserDAO;
import pt.axxiv.mariatasks.connection.labels.UserFields;
import pt.axxiv.mariatasks.data.User;
import pt.axxiv.mariataskswebapp.AppViewModel;

public class UserConfigController extends SelectorComposer<Window> {

    @Wire private Window userConfigWindow;
    @Wire private Textbox txGameAPI;
    @Wire private Textbox txBookAPI;

    private AppViewModel viewModel;

    @Override
    public void doAfterCompose(Window comp) throws Exception {
        super.doAfterCompose(comp);
        userConfigWindow = comp;

        viewModel = AppViewModel.fromSession();
        if (viewModel == null || viewModel.getCurrentUser() == null) {
            Executions.sendRedirect("/login.zul");
            return;
        }

        txGameAPI.setValue(viewModel.getCurrentUser().getGamesAPI());
        txBookAPI.setValue(viewModel.getCurrentUser().getBookAPI());
    }

    @Listen("onClick = #btnSave")
    public void onSave() {
        User user = viewModel.getCurrentUser();
        if(!txBookAPI.getValue().isEmpty()){
            user.setBookAPI(txBookAPI.getValue());
            new UserDAO().updateValue(viewModel.getCurrentUser().getId(), UserFields.BOOKS_API, txBookAPI.getValue());
        }

        if(!txGameAPI.getValue().isEmpty()){
            user.setGamesAPI(txGameAPI.getValue());
            new UserDAO().updateValue(viewModel.getCurrentUser().getId(), UserFields.GAMES_API, txGameAPI.getValue());
        }

        viewModel.setCurrentUser(user);

        Clients.showNotification("Configurations saved successfully", "info", null, "bottom_right", 2500, true);
    }
}
