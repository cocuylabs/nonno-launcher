# Launch posts (en-US) — drafts for plan 024

Drafts for JC to post by hand, after the production release passes Play review (plan 024, step 5). Nothing here is posted by Claude. Each channel has its own rules for developers: read them on the day and trim the post to fit.

Rules for every post (plan 024):

- The story is "I built it for my parents", with no names, numbers, or photos of them (D2). The lines in [brackets] are for JC to fill in or cut. Do not invent details.
- A promo code goes to anyone who asks and tells what was hard for them. It is never traded for a review (D4).
- Every Play link carries its own `utm_source` and `utm_campaign` (D5).
- The name and the logo follow `TRADEMARK.md` and `design/brand/`.

## Links

| Channel | Link |
| --- | --- |
| Show HN | `https://play.google.com/store/apps/details?id=xyz.cocuylabs.nonno&utm_source=hackernews&utm_campaign=launch` |
| r/AgingParents | `https://play.google.com/store/apps/details?id=xyz.cocuylabs.nonno&utm_source=reddit_agingparents&utm_campaign=launch` |
| r/eldercare | `https://play.google.com/store/apps/details?id=xyz.cocuylabs.nonno&utm_source=reddit_eldercare&utm_campaign=launch` |
| r/androidapps | `https://play.google.com/store/apps/details?id=xyz.cocuylabs.nonno&utm_source=reddit_androidapps&utm_campaign=launch` |
| Source code | `https://github.com/cocuylabs/nonno-launcher` |

## Show HN

**Title:** Show HN: Nonno – an Android home screen for older parents, with no internet permission

I built Nonno for my parents. [One or two lines from JC: why, in his words. For example, what kind of calls or apps worried him, without naming them.]

It replaces the home screen on an Android phone. The older adult gets large buttons, one action per screen, and plain warnings. An adult child pairs as the helper, in person, with a code on the screen. There is no account and no server.

What it does:

- Warns when a call shows signs of a scam (an unsaved foreign number, repeated calls, a failed caller check). The call still rings: missing a doctor or a delivery is worse than a spam call. The helper can opt in to silence risky calls.
- Keeps every newly installed app off the home screen until the helper allows it, and warns when a remote-control app shows up.
- Says what is wrong with the phone (silent, low battery, no internet) with the button that fixes it.
- Optional tools the helper turns on: favorites, a short "Is this a scam?" check, medicine reminders, a daily "I am fine", a magnifier, an encrypted settings backup, and Nonno as the phone app (answer and hang up with two big buttons, no swiping).

What it does not do: it has no `INTERNET` permission, so nothing leaves the phone, and it has no analytics and no ads. It does not read texts or WhatsApp. It cannot stop an install or close another app, and it says so on screen.

It is native Kotlin and Jetpack Compose, GPL-licensed: https://github.com/cocuylabs/nonno-launcher. On Google Play it is a one-time purchase: [Play link with UTM].

I would love to hear what was hard to set up, or what your parents ran into. I can send a promo code to anyone who wants to try it and tell me how it went.

## Reddit (r/AgingParents, r/eldercare)

**Title:** I built a simple home screen for my parents' Android phones to warn them about scam calls. Looking for honest feedback

My parents are older and live far from me. [JC: one line on what worried you.] So I built an Android home screen for them, called Nonno.

- Big buttons, one thing per screen, large type.
- When a call shows signs of a scam, a warning appears, but the phone still rings. It never hangs up on the doctor or the pharmacy.
- New apps stay off the home screen until I allow them, and it warns them if someone talks them into installing a remote-control app.
- An "I need help" button calls me with one tap.
- It has no internet permission, so nothing it sees leaves the phone.

It is not a guarantee against every scam, and it says so. It is a one-time purchase on Google Play, and the code is open.

If you set up phones for an older parent, I would like to know what is hardest for you. I can send a free code to anyone who wants to try it and tell me what did not work. I am not asking for reviews.

[Play link with UTM for the subreddit]

## r/androidapps

**Title:** [Dev] Nonno: a senior-friendly launcher with scam call warnings, no internet permission, open source

Short version of the Show HN post: what it does, what it does not do, no `INTERNET` permission, GPL, a one-time purchase, a promo code for anyone who wants to try it and tell what was hard. Check the subreddit's self-promotion rules on the day (some need a [Dev] tag or a given day of the week).
