@file:OptIn(ExperimentalLayoutApi::class)

package dev.limber.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.limber.core.profile.Activity
import dev.limber.core.profile.ActivityGroup
import dev.limber.core.profile.BandLevel
import dev.limber.core.profile.BandStyle
import dev.limber.core.profile.Choice
import dev.limber.core.profile.Equipment
import dev.limber.core.profile.EquipmentGroup
import dev.limber.core.profile.Goal
import dev.limber.core.profile.Injury
import dev.limber.core.profile.Profile
import dev.limber.core.profile.RollerDensity
import dev.limber.core.profile.RollerDiameter
import dev.limber.core.profile.RollerLength
import dev.limber.core.profile.Sex
import dev.limber.core.profile.Units
import dev.limber.core.profile.toggled
import dev.limber.profile.BasicsField
import dev.limber.profile.BasicsForm
import dev.limber.profile.ProfileDraft
import dev.limber.profile.ProfileSection
import dev.limber.ui.theme.LocalLimberColors
import limber.composeapp.generated.resources.Res
import limber.composeapp.generated.resources.age
import limber.composeapp.generated.resources.bands_details
import limber.composeapp.generated.resources.bands_level
import limber.composeapp.generated.resources.bands_style
import limber.composeapp.generated.resources.error_age
import limber.composeapp.generated.resources.error_height
import limber.composeapp.generated.resources.error_weight
import limber.composeapp.generated.resources.height
import limber.composeapp.generated.resources.injuries_empty
import limber.composeapp.generated.resources.injury_add
import limber.composeapp.generated.resources.injury_avoided
import limber.composeapp.generated.resources.injury_current
import limber.composeapp.generated.resources.injury_delete
import limber.composeapp.generated.resources.injury_no_area
import limber.composeapp.generated.resources.injury_past
import limber.composeapp.generated.resources.injury_surgery
import limber.composeapp.generated.resources.roller_density
import limber.composeapp.generated.resources.roller_details
import limber.composeapp.generated.resources.roller_diameter
import limber.composeapp.generated.resources.roller_length
import limber.composeapp.generated.resources.section_about_title
import limber.composeapp.generated.resources.section_about_why
import limber.composeapp.generated.resources.section_activities_title
import limber.composeapp.generated.resources.section_activities_why
import limber.composeapp.generated.resources.section_equipment_title
import limber.composeapp.generated.resources.section_equipment_why
import limber.composeapp.generated.resources.section_goals_title
import limber.composeapp.generated.resources.section_goals_why
import limber.composeapp.generated.resources.section_injuries_title
import limber.composeapp.generated.resources.section_injuries_why
import limber.composeapp.generated.resources.sex
import limber.composeapp.generated.resources.sex_hint
import limber.composeapp.generated.resources.stays_on_device
import limber.composeapp.generated.resources.unit_cm
import limber.composeapp.generated.resources.unit_ft
import limber.composeapp.generated.resources.unit_in
import limber.composeapp.generated.resources.unit_kg
import limber.composeapp.generated.resources.unit_lb
import limber.composeapp.generated.resources.units_imperial
import limber.composeapp.generated.resources.units_metric
import limber.composeapp.generated.resources.weight
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Max width of a form column, so fields don't stretch across a desktop window. */
val FORM_MAX_WIDTH = 640.dp

/** The big question each section asks, and one line on why. */
fun ProfileSection.title(): StringResource = when (this) {
    ProfileSection.ACTIVITIES -> Res.string.section_activities_title
    ProfileSection.EQUIPMENT -> Res.string.section_equipment_title
    ProfileSection.ABOUT_YOU -> Res.string.section_about_title
    ProfileSection.INJURIES -> Res.string.section_injuries_title
    ProfileSection.GOALS -> Res.string.section_goals_title
}

fun ProfileSection.why(): StringResource = when (this) {
    ProfileSection.ACTIVITIES -> Res.string.section_activities_why
    ProfileSection.EQUIPMENT -> Res.string.section_equipment_why
    ProfileSection.ABOUT_YOU -> Res.string.section_about_why
    ProfileSection.INJURIES -> Res.string.section_injuries_why
    ProfileSection.GOALS -> Res.string.section_goals_why
}

/**
 * The form for one [section], the same in onboarding and Settings. Changes go
 * into [draft] (About you into [basicsForm]); the caller decides when to save.
 * [onAddInjury]/[onEditInjury] open the map editor.
 */
@Composable
fun ProfileSectionContent(
    section: ProfileSection,
    draft: ProfileDraft,
    basicsForm: BasicsForm,
    onAddInjury: (() -> Unit)?,
    onEditInjury: (Injury) -> Unit,
) {
    val profile = draft.profile
    when (section) {
        ProfileSection.ACTIVITIES -> ActivitiesSection(profile.activities) { a -> draft.update { it.copy(activities = it.activities.toggled(a)) } }
        ProfileSection.EQUIPMENT -> EquipmentSection(profile) { p -> draft.update { p } }
        ProfileSection.ABOUT_YOU -> AboutYouSection(basicsForm)
        ProfileSection.INJURIES -> InjuriesSection(profile.injuries, onAddInjury, onEditInjury, onDelete = draft::deleteInjury)
        ProfileSection.GOALS -> ChoiceChips(Goal.entries, profile.goals) { g -> draft.update { it.copy(goals = it.goals.toggled(g)) } }
    }
}

@Composable
fun ActivitiesSection(selected: Set<Activity>, onToggle: (Activity) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        for (group in ActivityGroup.entries) {
            Column {
                GroupHeader(group.label)
                ChoiceChips(Activity.entries.filter { it.group == group }, selected, onToggle)
            }
        }
    }
}

@Composable
fun EquipmentSection(profile: Profile, onChange: (Profile) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        for (group in EquipmentGroup.entries) {
            Column {
                GroupHeader(group.label)
                ChoiceChips(Equipment.entries.filter { it.group == group }, profile.equipment) {
                    onChange(profile.copy(equipment = profile.equipment.toggled(it)))
                }
                if (group == EquipmentGroup.ROLLERS_BALLS && Equipment.FOAM_ROLLER in profile.equipment) {
                    DetailsCard(Res.string.roller_details) {
                        val roller = profile.foamRoller
                        DetailRow(Res.string.roller_length, RollerLength.entries, setOfNotNull(roller.length)) {
                            onChange(profile.copy(foamRoller = roller.copy(length = it.takeUnless { it == roller.length })))
                        }
                        DetailRow(Res.string.roller_diameter, RollerDiameter.entries, setOfNotNull(roller.diameter)) {
                            onChange(profile.copy(foamRoller = roller.copy(diameter = it.takeUnless { it == roller.diameter })))
                        }
                        DetailRow(Res.string.roller_density, RollerDensity.entries, setOfNotNull(roller.density)) {
                            onChange(profile.copy(foamRoller = roller.copy(density = it.takeUnless { it == roller.density })))
                        }
                    }
                }
                if (group == EquipmentGroup.BANDS_STRAPS && Equipment.RESISTANCE_BANDS in profile.equipment) {
                    DetailsCard(Res.string.bands_details) {
                        val bands = profile.bands
                        DetailRow(Res.string.bands_style, BandStyle.entries, bands.styles) {
                            onChange(profile.copy(bands = bands.copy(styles = bands.styles.toggled(it))))
                        }
                        DetailRow(Res.string.bands_level, BandLevel.entries, bands.levels) {
                            onChange(profile.copy(bands = bands.copy(levels = bands.levels.toggled(it))))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutYouSection(form: BasicsForm) {
    val errors = form.errors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.width(280.dp)) {
            listOf(Units.METRIC to Res.string.units_metric, Units.IMPERIAL to Res.string.units_imperial).forEachIndexed { i, (units, label) ->
                SegmentedButton(
                    selected = form.units == units,
                    onClick = { form.switchUnits(units) },
                    shape = SegmentedButtonDefaults.itemShape(i, 2),
                ) { Text(stringResource(label)) }
            }
        }
        FieldLabel(Res.string.height)
        if (form.units == Units.METRIC) {
            NumberField(form.heightCm, { form.heightCm = it }, Res.string.unit_cm, BasicsField.HEIGHT in errors, Modifier.width(140.dp))
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(form.heightFeet, { form.heightFeet = it }, Res.string.unit_ft, BasicsField.HEIGHT in errors, Modifier.width(110.dp))
                NumberField(form.heightInches, { form.heightInches = it }, Res.string.unit_in, BasicsField.HEIGHT in errors, Modifier.width(110.dp))
            }
        }
        ErrorText(BasicsField.HEIGHT in errors, Res.string.error_height)
        FieldLabel(Res.string.weight)
        NumberField(
            form.weight,
            { form.weight = it },
            if (form.units == Units.METRIC) Res.string.unit_kg else Res.string.unit_lb,
            BasicsField.WEIGHT in errors,
            Modifier.width(140.dp),
            decimal = true,
        )
        ErrorText(BasicsField.WEIGHT in errors, Res.string.error_weight)
        FieldLabel(Res.string.age)
        NumberField(form.age, { form.age = it }, null, BasicsField.AGE in errors, Modifier.width(140.dp))
        ErrorText(BasicsField.AGE in errors, Res.string.error_age)
        FieldLabel(Res.string.sex)
        ChoiceChips(Sex.entries, setOfNotNull(form.sex)) { form.sex = it.takeUnless { it == form.sex } }
        Text(stringResource(Res.string.sex_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(Res.string.stays_on_device), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun InjuriesSection(injuries: List<Injury>, onAdd: (() -> Unit)?, onEdit: (Injury) -> Unit, onDelete: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (injuries.isEmpty()) {
            Text(stringResource(Res.string.injuries_empty), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        for (injury in injuries) InjuryCard(injury, onClick = { onEdit(injury) }, onDelete = { onDelete(injury.id) })
        FilledTonalButton(onClick = { onAdd?.invoke() }, enabled = onAdd != null) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(Res.string.injury_add))
        }
    }
}

@Composable
private fun InjuryCard(injury: Injury, onClick: () -> Unit, onDelete: () -> Unit) {
    val colors = LocalLimberColors.current
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Row(modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    injury.areaLabels().joinToString(", ").ifEmpty { stringResource(Res.string.injury_no_area) },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Tag(stringResource(if (injury.current) Res.string.injury_current else Res.string.injury_past))
                    if (injury.surgery) Tag(stringResource(Res.string.injury_surgery))
                    if (injury.avoid) Tag(stringResource(Res.string.injury_avoided), colors.pain)
                }
                if (injury.note.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(injury.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(Res.string.injury_delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Tag(text: String, accent: Color? = null) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accent?.copy(alpha = 0.45f) ?: MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            // Light text on a tint: the purple itself is too dark to read on this background.
            color = if (accent != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/** Multi-select chips; a ticked chip shows a check, so the state never relies on color alone. */
@Composable
fun <T : Choice> ChoiceChips(choices: List<T>, selected: Set<T>, onToggle: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (choice in choices) {
            val on = choice in selected
            FilterChip(
                selected = on,
                onClick = { onToggle(choice) },
                label = { Text(choice.label) },
                leadingIcon = if (on) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun GroupHeader(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
private fun DetailsCard(title: StringResource, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
            content()
        }
    }
}

@Composable
private fun <T : Choice> DetailRow(label: StringResource, choices: List<T>, selected: Set<T>, onToggle: (T) -> Unit) {
    Column {
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ChoiceChips(choices, selected, onToggle)
    }
}

@Composable
private fun FieldLabel(text: StringResource) {
    Text(stringResource(text), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun ErrorText(show: Boolean, text: StringResource) {
    if (show) Text(stringResource(text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    suffix: StringResource?,
    isError: Boolean,
    modifier: Modifier,
    decimal: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { text -> onValueChange(text.filter { it.isDigit() || (decimal && (it == '.' || it == ',')) }.take(5)) },
        modifier = modifier,
        singleLine = true,
        isError = isError,
        suffix = suffix?.let { { Text(stringResource(it)) } },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
    )
}
