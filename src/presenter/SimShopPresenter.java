package presenter;

import model.SimSale;
import model.SimShopModel;
import view.SimShopView;

import java.util.List;
import java.util.function.Supplier;

public final class SimShopPresenter implements SimShopListener {
    private final SimShopModel model;
    private final SimShopView view;
    private final Supplier<String> formTariff;

    public SimShopPresenter(SimShopModel model, SimShopView view, Supplier<String> formTariff) {
        this.model = model;
        this.view = view;
        this.formTariff = formTariff;
    }

    @Override public void onAdd() { addSale(); }
    @Override public void onFilterChanged() { refresh(); }
    @Override public void onPeriodChanged() { refresh(); }
    @Override public void onStatTariffChanged() { refresh(); }

    private void addSale() {
        String[] fields = view.formValues();
        String error = model.tryAdd(fields[0], fields[1], fields[2], fields[3],
                fields[4], fields[5], formTariff.get());
        if (error != null) {
            view.showError(error);
            return;
        }
        view.clearError();
        refresh();
    }

    private void refresh() {
        List<SimSale> filtered = model.filtered(view.filterTariff(), view.filterName());
        view.showTable(filtered);
        view.showStatus(filtered.size(), model.filtered("Все", "").size(),
                model.revenue(filtered), model.average(filtered));
        view.showPeriodCount(model.countPeriod(filtered, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(filtered, view.statTariff()));
        view.showTop3(model.top3(filtered));
        view.showUnique(model.uniqueClients(filtered));
    }
}
