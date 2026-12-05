package jimlind.filmlinkd.system.discord.helper;

import java.util.Locale;
import javax.inject.Inject;
import javax.inject.Singleton;
import jimlind.filmlinkd.system.letterboxd.api.SearchApi;
import jimlind.filmlinkd.system.letterboxd.model.LbAbstractSearchItem;
import jimlind.filmlinkd.system.letterboxd.model.LbMember;
import jimlind.filmlinkd.system.letterboxd.model.LbSearchResponse;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import org.jetbrains.annotations.Nullable;

/** Interfaces with the web to handle account requests. */
@Singleton
public class AccountHelper {
  private static final int MAX_SEARCH_PAGES = 20;
  private static final int PER_PAGE = 10;
  private final SearchApi searchApi;

  /**
   * Constructor for this class.
   *
   * @param searchApi Letterboxd API Service to access search endpoint
   */
  @Inject
  AccountHelper(SearchApi searchApi) {
    this.searchApi = searchApi;
  }

  /**
   * Get a Letterboxd API Member object based on a command event that contains the account option.
   * There are several different commands that use this same pattern so it's easy to target them. We
   * need to use the website to reliably translate the name to an id (this isn't found on the API).
   * Then use that id to grab the full model from teh Letterboxd API.
   *
   * @param event The SlashCommandInteractionEvent that contains the account option
   * @return null if not found or a full Letterboxd API Member class
   */
  @Nullable
  public LbMember getMember(SlashCommandInteractionEvent event) {
    OptionMapping accountMap = event.getInteraction().getOption("account");
    String userName = accountMap != null ? accountMap.getAsString() : "";

    return getMemberFromAPI(userName.toLowerCase(Locale.ROOT));
  }

  /**
   * Paginate over API results searching for the right username. There is no guarantee that you find
   * the member in the first page or at all. Return null if nothing is available in the first 20
   * pages.
   *
   * @param userName The letterboxd username
   * @return LbMember The letterboxd member object (or null)
   */
  @Nullable
  private LbMember getMemberFromAPI(String userName) {
    String cursor = null;
    for (int pageNumber = 0; pageNumber < MAX_SEARCH_PAGES; pageNumber++) {
      LbSearchResponse response = this.searchApi.searchForMembers(userName, cursor, PER_PAGE);
      if (response == null) {
        return null;
      }

      cursor = response.getNext();
      for (LbAbstractSearchItem item : response.getItems()) {
        LbMember member = item.getMember();
        if (member == null || member.username == null) {
          continue;
        }
        if (userName.equals(member.username.toLowerCase(Locale.ROOT))) {
          return member;
        }
      }

      if (cursor == null) {
        return null;
      }
    }

    return null;
  }
}
