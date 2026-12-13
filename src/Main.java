import model.SimShopModel;
import presenter.SimShopPresenter;
import view.SimShopWindow;

import javax.swing.SwingUtilities;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createWindow(new SimShopModel()).setVisible(true));
    }

    static SimShopWindow createWindow(SimShopModel model) {
        SimShopWindow window = new SimShopWindow(model::allSales);
        SimShopPresenter presenter = new SimShopPresenter(model, window, window::formTariff);
        window.bind(presenter);
        presenter.onFilterChanged();
        return window;
    }
}
