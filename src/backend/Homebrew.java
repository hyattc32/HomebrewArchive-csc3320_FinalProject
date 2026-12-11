package backend;
/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: The Homebrew Archive
 * Date: 11/14/26
 */

import java.util.ArrayList;
import java.util.List;

public class Homebrew {

    private int homebrewId;
    private String name;
    private String description;
    private String categoryName;
    private String creatorUsername;
    private boolean published;

    private List<Ability> abilities;

    public Homebrew(int homebrewId, String name, String description,
                    String categoryName, String creatorUsername,
                    boolean published) {

        this.homebrewId = homebrewId;
        this.name = name;
        this.description = description;
        this.categoryName = categoryName;
        this.creatorUsername = creatorUsername;
        this.published = published;

        abilities = new ArrayList<>();
    }

    public void addAbility(Ability ability) {
        abilities.add(ability);
    }

    public int getHomebrewId() {
        return homebrewId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getCreatorUsername() {
        return creatorUsername;
    }

    public boolean isPublished() {
        return published;
    }

    public List<Ability> getAbilities() {
        return abilities;
    }

    @Override
    public String toString() {
        return name;
    }
}
