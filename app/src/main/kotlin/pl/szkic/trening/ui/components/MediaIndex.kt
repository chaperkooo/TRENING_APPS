package pl.szkic.trening.ui.components

import pl.szkic.trening.R

/** Media generated in Midjourney for each exercise: 3D render (dressed model), looping animation, muscle X-ray. */
data class ExerciseMedia(val image: Int, val video: Int, val xray: Int)

val EXERCISE_MEDIA: Map<String, ExerciseMedia> = mapOf(
    "bench" to ExerciseMedia(R.drawable.ex_bench, R.raw.anim_bench, R.drawable.xray_bench),
    "birddog" to ExerciseMedia(R.drawable.ex_birddog, R.raw.anim_birddog, R.drawable.xray_birddog),
    "bridge" to ExerciseMedia(R.drawable.ex_bridge, R.raw.anim_bridge, R.drawable.xray_bridge),
    "cardio" to ExerciseMedia(R.drawable.ex_cardio, R.raw.anim_cardio, R.drawable.xray_cardio),
    "ohp" to ExerciseMedia(R.drawable.ex_ohp, R.raw.anim_ohp, R.drawable.xray_ohp),
    "plank" to ExerciseMedia(R.drawable.ex_plank, R.raw.anim_plank, R.drawable.xray_plank),
    "pullup" to ExerciseMedia(R.drawable.ex_pullup, R.raw.anim_pullup, R.drawable.xray_pullup),
    "pushup" to ExerciseMedia(R.drawable.ex_pushup, R.raw.anim_pushup, R.drawable.xray_pushup),
    "rdl" to ExerciseMedia(R.drawable.ex_rdl, R.raw.anim_rdl, R.drawable.xray_rdl),
    "rope" to ExerciseMedia(R.drawable.ex_rope, R.raw.anim_rope, R.drawable.xray_rope),
    "row_db" to ExerciseMedia(R.drawable.ex_row_db, R.raw.anim_row_db, R.drawable.xray_row_db),
    "run" to ExerciseMedia(R.drawable.ex_run, R.raw.anim_run, R.drawable.xray_run),
    "split" to ExerciseMedia(R.drawable.ex_split, R.raw.anim_split, R.drawable.xray_split),
    "squat_bw" to ExerciseMedia(R.drawable.ex_squat_bw, R.raw.anim_squat_bw, R.drawable.xray_squat_bw),
    "squat_goblet" to ExerciseMedia(R.drawable.ex_squat_goblet, R.raw.anim_squat_goblet, R.drawable.xray_squat_goblet),
    "superman" to ExerciseMedia(R.drawable.ex_superman, R.raw.anim_superman, R.drawable.xray_superman),
    "swing" to ExerciseMedia(R.drawable.ex_swing, R.raw.anim_swing, R.drawable.xray_swing),
    "trxrow" to ExerciseMedia(R.drawable.ex_trxrow, R.raw.anim_trxrow, R.drawable.xray_trxrow),
)

fun media(id: String): ExerciseMedia = EXERCISE_MEDIA.getValue(id)
