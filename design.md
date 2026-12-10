# App Description and Design

#### Name
Cameron Munro

#### Matriculation Number
2424161

## App Overview

# App Name: IsItDry (Skatepark App)

Lists over 200 skateparks in scotland, sorted by name and including address and park type. The main feature is seeing if the park is wet or dry and when its next dry using a weather API and a drying calculation based on grass drying time modified for concrete of different types and drainage. Users can report if a park is wet and not showing on the app which stores the report in a database so other users can recieve the report. Indoor parks only show as dry but are kept so users can still find their location.

# Requirements Met
MUST - Basic UI, Basic Interactivity, State Management.
SHOULD - Lists in UI, Architecture Components, Multi-Screen Navigation, Internet Data, Error Handling.
COULD - None

## UI/UX and View Layer

![Park List Portrait](./Screenshots/List1.PNG)  ![Park List Landscape](./Screenshots/List2.PNG)
![Park Details Raining Now](./Screenshots/Details1.PNG) ![Park Details Reported Wet Past](./Screenshots/Details3.PNG)
![Park Details Reported Wet Now](./Screenshots/Details2.PNG) ![No load](./Screenshots/NoLoad.JPEG) 


"ParkListScreen" uses scaffold with lazycolumn of the clickable skatepark cards. They show skatepark name and "marqueed" address. While loading a CircularProgressIndicator shows. Error message with retry button shows when park list fails to load, option to retry so close and reopen app is not needed. "ParkDetailScreen" is a column of multiple text functions showing park name, address what3words, when rained, current status, when reported, and timeToNextDry. A "Wet?" button recieves input for users to report a wet park, report is a single tap and will update the screen instantly with "reported | just now"

Vertical arrangement keeps a good space between items, Material.Typography styles display text at better size. Strings displayed are in strings.xml allowing translation, except from parts that dont need translated like addresses what3words and park name.

"ParkListScreen" and "ParkDetailScreen" are stateless, they recieve values as parameters and send values as functions. Their states go to the "ParkListRoute" and "ParkDetailRoute" composables, then to parklist and parkdetails ViewModels.

When the device rotates the same column layout is used with its state being preserved and sizes to the full width of the screen. It works the same as portrait with scrolling and tapping to navigate.

## MVVM Architecture & State Manegement

"ParkListViewModel" exposes "ParkListUiState(parks: List, isLoading: Bool, errorMessage: String).
"SkateparkDetailViewModel" exposes "ParkDetailUiState(park: Skatepark, status: parkStatus, weather: WeatherResponse, rainNow: Bool, lastRainHousrsAgo: Int, nextDry: LocalDateTime, reportedTimeHoursAgo: Long, weatherError: Bool). Both have private MutableStateFlow which exposes a read-only StateFlow, that gets collected by .collectAsStateWithLifecycle. During configuration change the data isnt reloaded because the ViewModel survives and its state is held seperately.

User clicks "Wet?" to report wet - onWetClick triggers reportWet() - reportWet saves report to wetReportRepo & runs drying calc for a full soaked park, is copied to uiState - WetReportRepo sends report to wetReportApiService & StateFlow sends the new state - Screen is recomposed with updated status, hours ago reported and time to dry & Api service uses PUT which just replaces with new value and it uses url with that parkid to send time and bool from report of that park to db as json. 

Weather, wetReport and Park Repositories contain classes of fields shaped like their json so can be filled without manual map. @Serializable handles the object to json and back code. Retrofit turns the @Get wireframe into actual https request, it wraps api service calls in AppContainer so the ViewModel doesnt manage the url or any json. There is no local db so repos only pass data from the api. AppContainer builds once for ViewModel factories to read, (loss of internet only loses the reports and weather data not the park list).

No locally stored data so no Room db. All payload structures for GET and PUT parks, reports and weather below.


```json
// GET https://skateparkapp-a7248-default-rtdb.europe-west1.firebasedatabase.app/parks.json  
{ "alloa-skatepark": { "id": "alloa-skatepark", "name": "Alloa Skatepark",
  "address": "Bowmar Centre, Scott Crescent, Alloa, Clackmannanshire, Scotland, FK10 1BT",
  "what3words": "eyebrows.lorry.remembers", "parkType": "OUTDOOR",
  "latitude": 56.11, "longitude": -3.79, "drainage": "GOOD",
  "shade": "PARTLY", "surface": "WOOD", "sourceUrl": "[https://…](https://skateparks.skateboardscotland.com/view/alloa-skatepark/)" } }
```
One park for example but url sends list of over 200 objects keyed by id with same structure as below

```json
// GET/PUT https://skateparkapp-a7248-default-rtdb.europe-west1.firebasedatabase.app/reports/alloa-skatepark.json
{ "wet": true, "timeReported": "2026-12-08T23:00" }
```
 Goes to reports section instead of whole list. GET just sends the obj below, PUT replaces the current db entry with below and sends new entry back.

 ```json

// GET https://api.open-meteo.com/v1/forecast?latitude=56.621253&longitude=-3.869431&hourly=precipitation,et0_fao_evapotranspiration&past_days=2&forecast_days=2&timezone=Europe/London 
{ "hourly": { "time": ["2026-12-09T00:00"],
  "precipitation": [0.0], "et0_fao_evapotranspiration": [0.02] } }

ignoreUnknownKeys = true  // lets extra responses from open-meteo be ignored in the app.

```
 Requests the hourly forecast  for past 2 and future 2 days at the lat lon sent. sends back hourly precipitatin with time and the evapotranspiration which is the mm of water lost per hour from a crop, used (with no scientific proof) to measure concrete drying time.
 
## Navigation & Resilience

"ParkScreen" is an enum of "ParkList" and "ParkDetail". The navhost starts on list where click calls navigate(ParkScreen.ParkDetail.name). Routes are fixed names, selectPark() stores the id in SkateparkRepository.selectedParkId, ParkDetailsViewModel gets it from there. 

Network calls are in try/catch wrappers and display in Text(). Failed park load shows that with a retry button, failed getWeather shows error, failed saveReport shows error.






