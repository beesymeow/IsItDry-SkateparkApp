
| Permission | Reason | Data |
|---|---|---|
| INTERNET | Firebase Database holding list of skateparks and reports made. Accessing the Open-Meteo weather data | Holds id, name, address, coords, wet reports and time of those for parks. Weather data like precipitation and where it is. |
      

Only internet is used no other permissions requested. The app doesnt request anything it doesnt use so no location. User  selects from list what park they want no stored record of parks they frequently select. User reporting "wet" sends to the db parkid of park and boolean and timestamp of localtime. User has no way of choosing what information sent, only datetime + "yes" string when wetReport. Calls to Firebase and Open-Meteo are HTTPS nothing is written to local storage, data stays in viewmodel memory while use. All local config are in .gitignore not shipped the user. No API keys leaked either, Open-Meteo does not need. Firebase url is just address, doesnt give permission to manage db. TLS is used to secure. Users dont have accounts so cant be compromised.

In submission state theres no rate limit to reports sent. Anyone can report a park as wet from any location at any time if they set their device to it. Applying a cooldown to the report feature, for the length of the drying, would fix the rate limit. Serverside time used for reports prevents different device times affecting it also future parks from other timezones allow those to have right time. Using location data to ensure user is near park to report wet.
