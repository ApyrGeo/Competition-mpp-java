package comp.model;

public class Entity <T>{
    private T Id;

    public void setId(T id) {
        this.Id = id;
    }

    public T getId() {
        return Id;
    }
}
