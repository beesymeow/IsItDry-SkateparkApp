
| Permission | Reason | Data |
|---|---|---|
| INTERNET | Firebase Database holding list of skateparks and reports made. Accessing the Open-Meteo weather data | Holds id, name, address, coords, wet reports and time of those for parks. Weather data like precipitation and where it is. |
      

Only internet is used there is no other permissions on the device being requested. The app does not request anything it doesnt use so no location as the user  selects from list what parks they want and no record of parks they frequently select are kept. A user reporting "wet" sends to the db a parkid of park they  are on as well as a true boolean and timestamp of the time they pressed it. User has no way of choosing what information is sent either, only the datetime and "yes" string when reporting wet. Calls to Firebase and Open-Meteo are HTTPS and nothing is written to local storage, the data stays in viewmodel memory while in use. All local config files are in the .gitignore so not shipped with the app to the user. There are no API keys leaked either, Open-Meteo does not need one. Firebase url is just an address, doesnt give ability to manage the db. TLS is used to secure. Users dont have accounts so they cant be compromised.

In the submission state there is no rate limit to reports that can be sent. Anyone can report a park as wet from any location and any time if they set their device to it. Applying a cooldown to the report feature, maybe for the length of the drying period or 24h per person, would fix the rate limit. Serverside time used for reports would prevent different device times affecting it and also for future parks from other timezones allow those to have right time. Using location data to ensure a user is atleast near the park to be able to report wet.
