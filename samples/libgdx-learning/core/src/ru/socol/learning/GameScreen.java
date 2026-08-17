---
*** Begin Patch
*** Update File: samples/libgdx-learning/core/src/ru/socol/learning/GameScreen.java
@@
-                    for (CityData cd : cityDatas) {
-                        createCityFromData(cd);
-                    }
-
-                    phase = Phase.RUNNING;
+                    for (CityData cd : cityDatas) {
+                        createCityFromData(cd);
+                    }
+
+                    // build navigation graph from created cities/quarries
+                    NavigationSystem nav = new NavigationSystem(600f);
+                    engine.addSystem(nav);
+                    // give player system access to navigation (if present)
+                    if (playerSystem != null) playerSystem.setNavigationSystem(nav);
+
+                    phase = Phase.RUNNING;
*** End Patch
