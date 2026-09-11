package nl.wereldfietser.sprekers2.domain;

public class Topic {

    private Long id;
    private String name;
    private TopicType type;
    private boolean customOption;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TopicType getType() {
        return type;
    }

    public void setType(TopicType type) {
        this.type = type;
    }

    public boolean isCustomOption() {
        return customOption;
    }

    public void setCustomOption(boolean customOption) {
        this.customOption = customOption;
    }
}
