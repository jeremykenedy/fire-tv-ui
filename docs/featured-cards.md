# Featured cards

Open Preferences > UI settings > Cards > Featured card setup. Existing card and appearance controls remain available below it.

## Choose cards

Enable cards and select which published sources appear. Open **Artwork** and choose how pictures fit on Home.

- **Fit entire image** shows the whole picture and may leave space around it. This is the default.
- **Fill card (crop edges)** covers the card and crops the edges as needed.
- **Smart fit** fills the card if the image fits within your crop limit. Choose **5%** to protect more of the edges, **10%** for the original behavior or **20%** to fill more cards. Smart fit shows the whole picture if filling the card would exceed the limit.

For example, a picture that needs an 8% crop to fill the card stays whole at 5% and fills the card at 10% or 20%. The percentage counts both edges together.

<table>
  <tr>
    <td><img src="../art/screenshots/smart-crop-fivechoice-code258-api34.png" alt="Choose the maximum crop"><br>Choose the maximum crop</td>
    <td><img src="../art/screenshots/smart-crop-twentysaved-code258-api34.png" alt="Smart fit with a 20% limit"><br>Smart fit with a 20% limit</td>
  </tr>
</table>

All three keep the original proportions. Press Back to cancel or select a mode and return to Home to see the change. [Compare Fit and Fill](screenshots.md#historical-stable-15110-interface).

Select **Refresh sources** to check for published cards. The button shows the number of sources or **No published cards**. If you see **Partial results** or **Sources unavailable**, select **Retry sources** or open **Source details and refresh**. A source can publish multiple cards.

Hiding a source keeps its app tile visible. **Reload home cards** closes setup and rebuilds Home.

Select a card on Home, press Enter, or press the remote Menu button to open its controls. The menu names the exact current title and offers **Open**, **Full-screen artwork** when available, **Hide this title**, **Hide this feed** for channels, and **Hide all cards from &lt;app&gt;**, alongside feed navigation, ordering and settings. The visible `Menu: Card options` suffix has been removed.

**Open** runs the card's original provider action. Opening the controls does not launch the provider. **Hide this title** saves the exact selected item identity; another title sharing its playback link stays available. If the provider supplies no usable item identity, Open remains available and title hiding is omitted.

**Hide this feed** removes the selected channel from Home. For example, hide a movie channel and leave the same app’s sports channel visible. To restore a feed, open **Preferences > UI settings > Cards > Channel Cards**, check its box and choose **Save**. This setting follows the app and Android channel ID. A replacement channel with a new ID can appear again. System Watch Next has no individual channel to hide.

**Hide all cards from &lt;app&gt;** applies to the entire publishing app, including its other channels and Watch Next feeds. Its app tile remains visible. For personal Plex cards published by Fire TV UI, the publishing app can be Fire TV UI; that source choice covers its other published feeds too. This action does not infer a movie, show or series identity. Restore the source in Featured card setup, then choose **Reload home cards** to show its feeds again. Channels you hid separately stay hidden.

When there are no visible cards and both widgets and Big picture mode are off, Home moves the app grid up. Enabled widgets keep their row. After hiding a title, feed or app’s cards, focus returns to the app tile you came from if it is still available. Moving the remote first cancels that focus change.

With titles hidden, a card whose artwork is missing or fails to load shows its feed or app name. Focusing it still shows the current title. Successful artwork keeps the existing presentation; a late response for an older image does not replace the currently displayed image.

**Cards > Channel Cards** offers Manage cards under each channel. Back discards unsaved channel visibility changes. Save commits them. Both return focus to Channel Cards. Press Right or Menu on a channel to hide or restore individual titles. **Restore all cards in this channel** affects only that channel. The separate Hidden cards screen can restore titles across channels. Portable backups include hidden choices. These controls leave publisher rows and watch history alone.

Each app or logical channel keeps one fixed card on Home. Open **Cards > Card timers** to choose a global interval or a separate timer for each published channel card. Presets are 5, 8, 15 or 30 seconds, with custom whole seconds from 1 to 86400; Manual stops automatic changes for the selected scope. Existing installations keep their saved global interval, and new installations default to 8 seconds. A channel uses the global timer until you give it an override. **Use global** removes that channel's override, while **Use global timer for all channels** clears all overrides after confirmation. Both choices preserve the global interval and other card settings. The whole strip no longer advances automatically. The selected child remains in place across refresh when it is still available. Opening its menu or details holds that exact child so actions do not target a later title. Next title and Previous title change only that feed.

The global interval also controls Big picture artwork. Individual channel overrides control only the titles inside their fixed cards. Timers follow the stable channel identity when cards are reordered, and publishing fresh titles does not restart unchanged timers. An absent channel does not cause another channel to inherit its timer. Timer overrides are included in portable backups. Changing it applies when you return from settings. The focused card supplies its current child artwork when that wallpaper mode is selected. Existing item visibility, item order, feed order and source choices are preserved.

## Browse a feed

Select a Home card and choose **Browse titles in this feed**. The list shows the visible titles from that feed and marks the current one. Rotation pauses while you browse. In a long list, press Left or Right to move by a page. Use Up or Down for one title at a time. Press Back to return to card options or select a title to show it on Home. Select the updated card and choose **Open** to launch the provider’s action.

The picker appears for feeds with two or more visible titles. Hidden titles and other channels from the same app stay out of the list. If a title disappears during a refresh, reopen the list to choose another.

## Card titles

Open **Preferences > UI settings > Cards > Featured card setup > Card titles**. Press Select to apply a mode or Back to cancel.

| Mode | Home |
| --- | --- |
| Over artwork | Show the title on the image. |
| Below artwork | Put the title under the image and keep the artwork clear. |
| On focus only | Reveal the current title as you move between cards. A missing picture can still show the feed name. |

**Artwork** controls how the image fits. **Fit entire image** preserves the edges. **Fill card** crops to the card shape. Changing title placement keeps that choice and the original image proportions.

The **Hide featured cards titles** and **Text outside cards** switches in Cards reflect your choice. If both switches were enabled, the picker shows **Below artwork**. Choose **On focus only** to clear the outside label.

## Full-screen artwork

Highlight a Home card and press Select or Menu. Choose **Full-screen artwork** to see the entire image. The title and controls disappear after four seconds. Rotation stays paused.

- Press Select to open the selected title with the provider’s original action.
- Press Back to return to the same title and its menu. Close the menu to resume rotation.

Home uses its loaded picture, so a small thumbnail can look soft at full size. If the picture is missing or cannot be reused, the menu omits this option. The preview leaves your wallpaper and card cropping settings unchanged.

## Playback progress

Home uses each title’s last playback position and duration. When the app provides both, **Over artwork** shows the percentage watched beside the feed name. **Below artwork** shows the percentage and a bar along the bottom of the picture. **On focus only** shows progress for the highlighted title.

If a card has no saved position or duration, its label stays unchanged. Progress reflects the last data the app published. For personal Plex feeds, select **Refresh my library cards** and reload Home. The player controls whether it can resume the title.

## Card size

Choose **Featured card setup > Channel card size** for Default, Compact, Standard, Large or a custom width and height. Default preserves the original layout. One size applies to all channel cards; widget dimensions remain independent. Existing Fit/Fill and title choices remain available. Changes apply when returning Home and are included in backups and saved setups.

## Title order

Open **Preferences > UI settings > Cards > Channel Cards**. Highlight a channel and press Right or Menu. Use **Move up** or **Move down** beside a title to change the rotation order on Home. Focus follows the title and stays on a move button, switching direction at the ends of the list.

A title that temporarily disappears keeps its saved place while you move other titles. It returns to that place if the publisher supplies the same identity. New titles follow your saved ones.

Choose **Use publisher order** to clear custom positions in this channel, including those held for unavailable titles. Cancel is selected first. Choose **Use publisher order** again to confirm or press Back to leave your order in place. The button appears only for channels with saved positions. Hidden titles stay hidden and other channels keep their order.

## Widget spacing

Go to **Preferences > UI settings > Cards > Featured card setup > Arrange widgets and cards > Widget spacing**. Choose **Compact (8 dp)**, **Default (16 dp)** or **Wide (24 dp)**. Press Select to save or Back to cancel.

In the widget row, this changes the gaps between columns and between two small widgets in a column. If widgets and cards share a row, the vertical gap changes and the card row keeps its own horizontal spacing. The choice stays with your saved setups and backups.

## Arrange widgets and cards

Choose **Arrange widgets and cards** in Featured card setup or the selected card's controls. With **Show widgets and cards together: Off** (the default), use **Move left** or **Move right** to arrange channel cards. Your existing layout choice carries over.

When a channel disappears, you can still move its neighbors. For example, if the middle of three channels goes offline, swap the two remaining channels. The middle channel returns between them when the app publishes it again with the same identity. New channels follow the saved ones. **Reset top-level order** clears the saved positions, including places held for missing channels.

Turn the option On to place widget columns and channel cards in one horizontal row. Move left and Move right change their shared order. Each column keeps the existing packing of one large widget or two small widgets; use the existing widget controls to change individual widgets. This mode shows widget columns even when the separate Widgets setting is Off, without changing that saved setting. Turning mixed mode Off restores the separate layout and its original feed order.

After moving a feed into place, turn on **Reserve space for hidden or unavailable feeds** to keep its position visible. Home shows **Reserved space** without a name, artwork or action. The D-pad skips the tile. When the same feed returns, its card fills the space again. This option starts off. Switch it off to close gaps while keeping the saved order. Hiding all cards also hides reserved spaces.

This is separate from Move up and Move down inside a feed. Existing card timers, title hiding, source visibility, artwork and card size controls remain available. Hidden or unavailable feeds retain their saved shared positions. Reset shared order resets only the mixed order; Reset top-level order remains available with mixed mode Off. Shared order and the mode choice are included in portable backups and named setups.

See the [current native screenshots](screenshots.md#current-stable-interface) for the shared row and arrangement controls.

## App recommendations

Open **Featured card setup > Source details and refresh**. The **App recommendation cards** button above the app list shows the current status. Select it to review setup. Press Back to refresh the report.

| Status | What it means |
| --- | --- |
| Off | The launcher is not importing recommendations from notifications. |
| Notification access needed | The option is on. Use **Manage notification access** if you want to allow it. |
| Waiting for connection | Access is allowed. Refresh after Android connects the listener. |
| Connected | The launcher can receive shared recommendations. An app may still have no cards. |

App recommendation cards are optional and require Android notification access. Enable the option and open Manage notification access to grant it explicitly. The launcher accepts recommendation notifications from supported installed apps, including Plex, Netflix, Tubi, Prime Video, Live TV, Fire IPTV, OwnTV, OpenIPTV, Spotify, Luna, Sling, AirPlay, News, Hulu, Amazon Music and YouTube. A listed app may publish no recommendations on a particular TV.

Cards use the app's original action. If the app changes that action, renames the title or withdraws the recommendation, choose **App recommendation setup > Refresh app recommendations**, then **Reload home cards**. The provider decides whether a valid action opens a movie, a profile picker or its own Home screen.

Other notification categories and actions created by a different package are ignored. Notification access and private recommendation artwork stay on that TV. URI artwork is read only through the producer's normal content-provider access or a reviewed public HTTPS image host, with bounded downloads and image dimensions. Turning the option off or removing access withdraws its cards.

Each original service has its own visibility choice in Featured card setup. A card's **Hide all cards from [service]** action uses that same choice. Imported recommendations no longer share one Fire TV UI hide switch. Existing individual-title hides keep their identities. If you previously hid the whole Fire TV UI publisher, that saved choice is retained; show that publisher through the existing App manager card setting before selecting individual services.

### Browse titles by app

Open **Featured card setup > App recommendation cards > Browse titles by app**. The number beside each app counts visible listings across Watch Next, recommendations and shared channels. An app needs to publish a visible card to appear. The examples use sample publishers.

<table>
  <tr>
    <td><img src="../art/screenshots/browse-app-titles-apps-code264-api34.png" alt="Choose an app with visible titles"><br>Choose an app with visible titles</td>
    <td><img src="../art/screenshots/browse-app-titles-movies-code264-api34.png" alt="Browse a sample channel"><br>Browse a sample channel</td>
    <td><img src="../art/screenshots/browse-app-titles-details-code264-api34.png" alt="Open a title or save it to Tonight"><br>Open a title or save it to Tonight</td>
  </tr>
</table>

Pick an app, then choose a title. Use **Open in** to follow the publisher’s link or **Save to Tonight** to keep it on your [Tonight watchlist](configuration.md#tonight-watchlist). Opening a link can take you to the publisher’s details or profile screen. Some cards have no supported link.

Press Back to return to the selected title and again to return to the app list. **Refresh titles** checks the latest listings. Hiding a card here also hides it on Home. This browser leaves the regular What to Watch filters alone.

### Cards per app

Open **Featured card setup > App recommendation cards > Cards per app**. Select an app and choose **Automatic** or up to **1**, **3**, **5** or **10** cards. Back cancels the choice. After saving, the list returns to the same app so you can adjust another one.

<table>
  <tr>
    <td><img src="../art/screenshots/app-card-limits-settings-code263-api34.png" alt="Cards per app in recommendation setup"><br>Cards per app in recommendation setup</td>
    <td><img src="../art/screenshots/app-card-limits-options-code263-api34.png" alt="Choose a Netflix limit"><br>Choose a Netflix limit</td>
    <td><img src="../art/screenshots/app-card-limits-both-code263-api34.png" alt="Different limits for Netflix and Prime Video"><br>Different limits for Netflix and Prime Video</td>
  </tr>
</table>

The newest eligible recommendations stay on the list. Different versions of an app share a custom limit. Choose **Automatic** to remove it. You can set a limit before allowing notification access. Saving your choice does not grant access or dismiss notifications. When recommendations are on, let the list refresh and choose **Reload home cards**.

The shared notification limit remains 96 cards, with at most 24 from one package. When more apps publish recommendations, the allowance is shared across those active packages so one group cannot fill the entire strip. Artwork failures retain the title and original action.

### Source details

**Source details and refresh** lists each requested service and distinguishes an absent app, an installed app without shared cards, published card counts, and unreadable provider access. These counts include hidden published items. A service listed here is not a guarantee that its Fire TV app exposes content. AirPlay receiver status and music playback controls are not recommendation cards. The OpenPTV request corresponds to the installed OpenIPTV app package.

System Watch Next, Android preview channels and app recommendation notifications are separate sources. Source status distinguishes empty feeds from unavailable access. Amazon catalog integration does not automatically provide a feed to a third party launcher.

## Personal Plex server

Connect your server in Plex setup and approve the displayed code at plex.tv/link. Credentials are encrypted in device storage and excluded from portable backups. Existing connections can recheck their approved registration without requesting another code.

Open **Library feeds and activity users**. The default feeds are Continue Watching, New movies and New TV episodes. Select **New titles** to change how additions appear.

- **Recently Added** combines new movies and episodes in server order.
- **Separate movies and episodes** restores the two feeds.
- **Movies only** or **TV episodes only** shows one type of addition.
- **Off** hides all three new-title feeds and leaves Continue Watching and activity feeds alone.

Individual switches remain available. If you turn on Recently Added alongside either separate feed, the chooser shows **Custom** and a title can appear twice. Press Back in the chooser to keep your current settings. Return to **Refresh my library cards**, then reload Home.

If Plex sends an incomplete library response, the refresh stops before replacing the cards. Check the server and select **Refresh my library cards** again. A successful empty response clears the old titles for that feed.

### My Continue Watching

Turn on **Continue Watching** and open **My Continue Watching** in **Library feeds and activity users**. This choice applies to the connected account. Other Plex Home profiles keep their own order.

<table>
  <tr>
    <td><img src="../art/screenshots/plex-progress-choice-code260-api34.png" alt="Choose how to show Continue Watching"><br>Choose how to show Continue Watching</td>
    <td><img src="../art/screenshots/plex-progress-first-code260-api34.png" alt="Show unfinished titles first"><br>Show unfinished titles first</td>
    <td><img src="../art/screenshots/plex-progress-only-code260-api34.png" alt="Show only unfinished titles"><br>Show only unfinished titles</td>
  </tr>
</table>

- **Plex order** keeps the server’s original list.
- **In progress first** puts unfinished titles before the rest and keeps the server’s order within each group.
- **In progress only** leaves out titles without a saved position and titles at or past the end. The row can be empty.

Both progress options check up to 12 titles before applying the card limit. A saved position counts even if Plex has no duration. Press Back to cancel, or select an option, return to **Refresh my library cards** and reload Home. The choice only changes which cards appear and in what order.

### Watch history

Turn on **Recently watched**, then choose **Watch history**. Press Back to cancel or choose a range. Return to **Refresh my library cards** and reload Home.

<table>
  <tr>
    <td><img src="../art/screenshots/plex-history-choice-code261-api34.png" alt="Pick a time range"><br>Pick a time range</td>
    <td><img src="../art/screenshots/plex-history-day-code261-api34.png" alt="Show the last 24 hours"><br>Show the last 24 hours</td>
    <td><img src="../art/screenshots/plex-history-restart-code261-api34.png" alt="A saved week after restart"><br>A saved week after restart</td>
  </tr>
</table>

**Any time** keeps the existing list. **Last 24 hours**, **Last 7 days** and **Last 30 days** count back from the TV clock when you refresh. Each refresh checks up to 100 of the latest history entries available to your account. Older records beyond that page may be missing even if they fall inside your range.

A range skips missing and future watch dates. If two selected viewers watched the same title, only viewers who watched it within the range appear on the card. Currently playing and Continue Watching ignore the time range. Changing the range leaves the history on your Plex server intact.

### Activity viewers

Currently playing and Recently watched are optional. Continue Watching belongs to the authorized account. Activity feeds can filter one or more users actually visible to that account. When an activity record has no user ID, the viewer list and both activity feeds use its Plex account number. A supplied user ID takes priority. If names match, **Activity users** shows a number beside each name. Open **Activity users**, then choose **Currently playing**, **Recently watched** or **Both feeds**. Select up to 32 viewers and choose **Save selection**. **All available** removes the filter for the chosen feed or feeds. Refresh library cards and reload Home to apply the changes.

An existing viewer selection applies to both feeds until you change one. When the filters differ, **Both feeds** opens with no boxes checked. Save a new selection to replace both filters, or press Back to keep them. A selected viewer who drops out of a server response stays listed by account number. When selected viewers share the same name and title, their numbers appear on the activity card.

Other users' Continue Watching opens a separate Plex Home profile picker: select an authorized profile to add its own feed, or remove it later. Protected profiles require their own PIN. Each profile uses a separately authorized server credential; activity history is never presented as another user's Continue Watching. The server's permissions determine which sessions and history are available.

Choose a requested card count per feed. The combined cache limits the effective total to 24 cards. Disabling a feed removes its cards after the next successful update. A failed request preserves the prior working connection.

Choose **Open** in a personal card's controls. The launcher checks the server and title. **Request title details in Plex** keeps focus during the check. Pressing Select again while it runs has no effect. If the server is unavailable, select **Retry item check** after reconnecting. If a profile choice takes you to Plex Home, return to the card to retry the details request. You can also choose **Open Plex to find the title manually**. That opens the app without a title link. Choose Play or Resume inside Plex. The status above the buttons describes the request sent to Plex. It cannot confirm which screen Plex displayed.

The item screen shows available saved progress, **Request title details in Plex**, and **Hide this movie**, **Hide this show**, or **Hide this episode** when the server identifies the item type. **Hide this item** remains available while metadata loads or is unavailable. Hiding saves that exact published item and returns Home. For a verified Plex show or episode, **Hide entire show** also hides the show and its episodes, including episodes published later. The rule uses the Plex server and series identity, never a title match. Existing published episodes are checked before the rule is saved; if they cannot be verified, individual hiding remains available. **Hidden cards** lists the show by name even when its feed is unavailable. Restoring the entire show preserves episodes you hid individually. Other providers retain their individual-title controls. **Hide all cards from Plex** hides Plex recommendations and personal Plex feeds while preserving other services. **Plex feed settings** opens the existing feed controls. It does not offer an unverified automatic Resume action. Plex may request a household profile selection before opening the item. The installed Plex app may consume an external item request while selecting a household profile and return to Plex Home. Automatic card-to-item handoff and offset resume are not verified on that version. The original TV check confirmed playback only after manually choosing the matching Continue Watching item inside Plex. Other installed Plex versions may behave differently.

## Plex recent additions widget

Enable **Preferences > UI settings > Widgets** and return to Home. Choose **Add Widget > Plex recent additions** and select **Add** or **Add Small**. If this TV needs a connection, open the widget and select **Plex setup**. Follow the [personal server instructions](#personal-plex-server).

The widget checks the saved server account independently of the Recently Added card feed. It shows the first visible title and the number of visible results from the latest 12 entries. Select the widget to browse them in server order. Choose an item to see its details. Press Back to return to the list.

Home checks once a minute while active. **Refresh additions** requests a fresh list. If the server is unavailable or its identity changes, verify the saved connection and select **Retry**. Home respects hidden titles, hidden shows and the Plex card visibility setting. Use **Widget privacy** to display counts or hide the preview.

<table>
  <tr>
    <td><img src="../art/screenshots/plex-recent-picker-code236-api34.png" alt="Plex recent additions in Add a widget"><br>Plex recent additions in Add a widget</td>
    <td><img src="../art/screenshots/plex-recent-noaccount-code236-api34.png" alt="Plex setup selected on a TV with no saved server"><br>Plex setup selected on a TV with no saved server</td>
    <td><img src="../art/screenshots/plex-recent-setup-code236-api34.png" alt="Connect your Plex server"><br>Connect your Plex server</td>
  </tr>
</table>

## Check saved Plex access

Open **Your Plex library cards** and choose **Check saved Plex access**. The check uses the server saved on this TV. Editing the address field alone does not change that connection. You can run this after an update without refreshing or replacing your Home cards.

- **Server accessible** means the saved account or profile reached the expected server. Individual libraries and titles can have their own restrictions.
- If the main account needs another sign-in, try **Refresh my library cards**. If a single profile needs authorization, open **Library feeds and activity users > Other users' Continue Watching** and authorize that profile again.
- If the server is unavailable, check its address and network connection. If the server identity changed, the check stops before trying the saved accounts.

Choose **Done** or press Back to return. A check keeps your cards and saved sign-ins. Account credentials stay on this installation and are excluded from both text and picture backups.

## Ratings and reviews

Choose a personal Plex card on Home. Below **Request title details in Plex**, you can compare scores from Rotten Tomatoes, IMDb and TMDB when the server supplies them. Each score is out of ten. Critic and audience scores have separate labels when identified. Missing data leaves the usual controls in place.

Press Down to reach a review. The button shows the destination domain and, when available, the writer and publication. Select opens the link in an installed browser or compatible app. Press Back to return. If the TV has no compatible app, you can still open the title in Plex.

The launcher reads ratings and up to six distinct review links from the same title response. It skips links with embedded credentials, ports, queries or fragments and only offers HTTPS links. It sends no Plex credentials to the review site. The site can see your visit when you choose to open it.
