package comp.network.dtos;

import java.io.Serializable;

public class CountDTO implements Serializable {
    private String name;
    private Long count;

    public CountDTO(String name, Long count) {
        this.name = name;
        this.count = count;
    }
    public String getName() {
        return name;

    }
    public void setName(String name) {
        this.name = name;
    }
    public Long getCount() {
        return count;

    }
    public void setCount(Long count) {
        this.count = count;
    }

}
