package pos.presentation.productos;

import pos.Application;
import pos.logic.Categoria;
import pos.logic.Producto;
import pos.logic.Service;
import pos.presentation.ThreadListener;

import java.util.List;

public class Controller implements ThreadListener {
    View view;
    Model model;

    SocketListener socketListener;

    public Controller(View view, Model model) {
        model.init();
        this.view = view;
        this.model = model;
        model.setCategorias(Service.instance().search(new Categoria()));
        model.setList(Service.instance().search(model.getFilter()));
        view.setController(this);
        view.setModel(model);

        try {
            socketListener = new SocketListener(this, ((Service)Service.instance()).getSid());
            socketListener.start();
        } catch (Exception e) {}
    }

    @Override
    public void deliver_message(String message) {
        try { search(new Producto()); } catch (Exception e) { }
        System.out.println(message);
    }

    public void search(Producto filter) throws  Exception{
        model.setFilter(filter);
        List<Producto> rows = Service.instance().search(model.getFilter());
        model.setMode(Application.MODE_CREATE);
        model.setList(rows);
    }

    public void save(Producto e) throws  Exception{
        switch (model.getMode()) {
            case Application.MODE_CREATE:
                Service.instance().create(e);
                break;
            case Application.MODE_EDIT:
                Service.instance().update(e);
                break;
        }
        //model.setFilter(new Producto());
        search(model.getFilter());
        this.clear();
    }

    public void edit(int row){
        Producto e = model.getList().get(row);
        try {
            model.setMode(Application.MODE_EDIT);
            model.setCurrent(Service.instance().read(e));
        } catch (Exception ex) {}
    }

    public void delete() throws Exception {
        Service.instance().delete(model.getCurrent());
        search(model.getFilter());
        this.clear();
    }

    public void clear() {
        model.setMode(Application.MODE_CREATE);
        model.setCurrent(new Producto());
    }

    public void stop(){
         socketListener.stop();
    }
}
