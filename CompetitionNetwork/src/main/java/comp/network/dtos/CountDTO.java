package comp.network.dtos;

import java.io.Serializable;

public class CountDTO implements Serializable {
    private String Name;
    private Long Count;

    public CountDTO(String name, Long count) {
        this.Name = name;
        this.Count = count;
    }
    public String getName() {
        return Name;

    }
    public void setName(String name) {
        this.Name = name;
    }
    public Long getCount() {
        return Count;

    }
    public void setCount(Long count) {
        this.Count = count;
    }

}
//protoc --proto_path=. --java_out=../Project_Java/CompetitionNetwork/src/main/java/comp/network/protobuff ./CompetitionProtocol.proto
