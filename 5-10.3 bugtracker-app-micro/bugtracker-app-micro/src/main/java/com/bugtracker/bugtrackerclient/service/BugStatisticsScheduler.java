package com.bugtracker.bugtrackerclient.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Component;

@Component
public class BugStatisticsScheduler {

    @Autowired
    private IBugTrackerService trackerServ;

    /* used for scheduler or in service layer. no HTTP */
    @Autowired
    private AuthorizedClientServiceOAuth2AuthorizedClientManager cliMgr;


    /* midnight run */
//    @Scheduled(cron = "@daily")
    @Scheduled(fixedDelay = 5000)
    public void dumpStatistics() {
        System.out.println("==> firing dumpStatistics()");

        // Build an OAuth2 request for the Okta provider
        OAuth2AuthorizeRequest authorizeRequest = OAuth2AuthorizeRequest.withClientRegistrationId("bugstat")
                .principal("bugtracker-stats")
                .build();

        // Perform the actual authorization request using the authorized client service and authorized client
        // manager. This is where the JWT is retrieved from Keycloak
        OAuth2AuthorizedClient authorizedClient = this.cliMgr.authorize(authorizeRequest);

        // Get the token from the authorized client object
        OAuth2AccessToken token = authorizedClient.getAccessToken();
        System.out.println("Token = " + token.getTokenValue());

        BugStatistics statistics = trackerServ.getBugStatistics(token.getTokenValue());
        System.out.printf("Open : %d, Closed : %d\n",
                statistics.numOpen(), statistics.numClosed());
    }

}
