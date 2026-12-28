package io.buszi.kitchenlab.core.watch

/**
 * What the first released watch app reads. Watches in use depend on it, so NEVER change these texts. If a test with
 * them fails, the change to the contract is wrong.
 */
internal object SampleV1 {
    const val SUMMARY = """{
        "sections": [{"id": "timers", "title": "Timers"}, {"id": "active", "title": "In progress"}, {"id": "planned", "title": "Planned"}],
        "items": [
            {
                "id": "timer/1", "title": "Barley", "places": [{"sectionId": "timers", "fromMillis": 0}], "subtitle": "Orzotto", "detail": "",
                "color": "#E07A54", "onColor": "#2A0F05", "icon": "timer", "steps": [],
                "countdown": {"endsAtMillis": 1200000, "endedText": "Time is up"}, "link": "app://item/1",
                "buttons": [{"id": "timer/1/add", "label": "+1 min"}, {"id": "timer/1/stop", "label": "Stop"}]
            },
            {
                "id": "bake", "title": "Bread",
                "places": [{"sectionId": "planned", "fromMillis": 0}, {"sectionId": "active", "fromMillis": 1000}, {"sectionId": null, "fromMillis": 9000}],
                "subtitle": "Sat 26 Dec, 19:00", "detail": "1 loaf", "color": "#E07A54", "onColor": "#2A0F05", "icon": "loaf",
                "steps": [{"title": "Knead", "note": "24°C", "startsAtMillis": 1000}, {"title": "Bake", "note": "", "startsAtMillis": 5000}],
                "countdown": null, "link": "app://item/bake", "buttons": []
            }
        ],
        "icons": {"loaf": {"size": 24.0, "paths": [{"data": "M0,0h24v24z", "isEvenOdd": true}]}}
    }"""

    const val PRESS = """{"buttonId": "timer/1/stop"}"""
    const val PRESS_RESULT = """{"isDone": true}"""
    const val APP = """{"versionName": "1.0.0"}"""
}
