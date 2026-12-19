# Fluid Desktop and icons

The pipa product includes AxPcMode in system_ext. Open **Fluid Desktop** in
the app drawer. With a presentation display connected, select the tablet or
monitor. The desktop uses Android freeform windows, so system policy and app
resize support determine whether an app opens in a window. Exit from the
desktop Start menu. The normal launcher remains the default home app.

The desktop is based on [AxPcMode](https://github.com/AxionAOSP/android_packages_apps_AxPcMode/tree/8d3eaffbcdb075ab406694bba72ae73317c67289).
The Compose view lifecycle helper comes from
[Axion SDK](https://github.com/AxionAOSP/android_axion_sdk/tree/90f7b74f2123663da7137eeb905fe36f9a21ab53).
The port uses platform settings, the local calendar and OmniJaws weather
provider. Weather depends on an enabled provider with cached data.

FluidIcons supplies the matching foreground and background layers from the
ColorOS tablet reference image, under my_product/media/theme/uxicons/hdpi.
These images are third-party assets. The Apache license on the source code
does not grant rights to the vendor artwork. The package map is in FluidIcons.java.
The launcher prioritizes explicit icon-pack overrides and keeps live clock
and calendar providers. Unmapped apps keep their own artwork.

## Pipa checks

* Start the desktop, pin an app, close it and start another window. Check
  window sizing, task previews, keyboard navigation, media and notifications.
* Connect a monitor, launch a secondary session, try the touchpad and
  disconnect. Check that the tablet taskbar survives and normal navigation
  returns on exit. Repeat with gesture and three-button navigation.
* Choose the Fluid lock clock and place a Fluid clock widget on the current
  home page. Resize and move it. Unlock with and without notifications in
  both orientations. Repeat with animations disabled and the widget removed.
* Check the dock, folders, search and desktop app list. Apply an explicit
  icon pack and confirm that the launcher honors its overrides.
