package jimlind.filmlinkd.system.letterboxd.api;

import javax.inject.Inject;
import jimlind.filmlinkd.system.letterboxd.model.LbSearchResponse;
import jimlind.filmlinkd.system.letterboxd.model.LbSearchResultType;
import jimlind.filmlinkd.system.letterboxd.utils.UrlUtils;

/** Implements <a href="https://api-docs.letterboxd.com/#operation-GET-search">GET /search</a>. */
public class SearchApi {
  private final Client client;

  /**
   * Constructor for this class.
   *
   * @param client The Letterboxd API client that does authorization and object casting.
   */
  @Inject
  SearchApi(Client client) {
    this.client = client;
  }

  /**
   * Searches for member data from the Letterboxd API.
   *
   * @param userLid The Letterboxd user id
   * @param perPage Number of records to get per page
   * @return The response from the search API as {@link LbSearchResponse}
   */
  public LbSearchResponse searchForMembers(String userLid, String cursor, int perPage) {
    if (userLid.isBlank()) {
      return null;
    }

    String uriTemplate = "search/?input=%s&include=%s&cursor=%s&perPage=%s";
    String input = UrlUtils.encodePath(userLid);
    String path =
        String.format(uriTemplate, input, LbSearchResultType.MemberSearchItem, cursor, perPage);

    LbSearchResponse searchResponse = this.client.get(path, LbSearchResponse.class);
    if (searchResponse == null || searchResponse.getItems().isEmpty()) {
      return null;
    }
    return searchResponse;
  }
}
