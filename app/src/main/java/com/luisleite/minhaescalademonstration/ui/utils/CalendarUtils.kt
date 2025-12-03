package com.luisleite.minhaescala.ui.utils

import android.util.Log
import com.luisleite.minhaescala.data.local.json.decoderControl
import com.luisleite.minhaescala.data.local.model.Commitment
import com.luisleite.minhaescala.data.local.model.Occurrence
import net.fortuna.ical4j.model.DateList
import net.fortuna.ical4j.model.ParameterList
import net.fortuna.ical4j.model.Period
import net.fortuna.ical4j.model.Recur
import net.fortuna.ical4j.model.component.VEvent
import net.fortuna.ical4j.model.parameter.Value
import net.fortuna.ical4j.model.property.DtStart
import net.fortuna.ical4j.model.property.ExDate
import net.fortuna.ical4j.model.property.RDate
import net.fortuna.ical4j.model.property.RRule
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.Temporal


fun getUpcomingOcurrences(
    commitments: List<Commitment>, year: Int, month: Int
): List<Occurrence> {

    val zoneId = ZoneId.systemDefault()

    val rangeStart = LocalDate.of(year, month, 1).atStartOfDay(zoneId)

    val rangeEnd = LocalDate.of(year, month, 1).plusMonths(1).atStartOfDay(zoneId)

    return commitments.flatMap { commitment: Commitment ->

        try {
            val dtstart = DtStart(ZonedDateTime.parse(commitment.dtstart))
            // Evento sem recorrência
            if (commitment.rruleString == null) {
                if (dtstart.date in rangeStart..<rangeEnd) {
                    return@flatMap listOf(
                        Occurrence(
                            id = commitment.id,
                            date = dtstart.date.toInstant(),
                            title = commitment.title,
                            color = commitment.color,
                            isAlarmEnabled = commitment.isAlarmEnabled,
                            reminder = commitment.reminder
                        )
                    )
                }
                return@flatMap emptyList()
            }

            // Cria o evento
            val event = VEvent(dtstart.date, commitment.title)

            //RRULE
            if (commitment.rruleString.contains("RRULE")) {
                val rruleString = commitment.rruleString.split(";")[0].substring(6)
                Log.d("RRULE", "rruleString: $rruleString")

                val until = commitment.rruleString.split(";").find { it.contains("UNTIL") }
                val untilDate = until?.split("=")[1]
                Log.d("RRULE", "untilDate: $untilDate")
                val parameterList = ParameterList(listOf(Value.DATE_TIME))

                event.add<VEvent>(RRule<ZonedDateTime>(Recur(rruleString)))

            } else {
                event.add<VEvent>(RRule<ZonedDateTime>(Recur<ZonedDateTime>(commitment.rruleString)))
            }

            // EXDATE (exceptions)
            val exceptionDates =
                commitment.recurrenceExceptions?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
                    ?.mapNotNull { dateStr ->
                        try {
                            ZonedDateTime.parse(dateStr)
                        } catch (e: Exception) {
                            Log.e("OCURRENCE", "Erro ao parsear exceção: $dateStr", e)
                            null
                        }
                    }

            if (!exceptionDates.isNullOrEmpty()) {
                val params = ParameterList(listOf(Value.DATE_TIME))
                val dateList = DateList<ZonedDateTime>(exceptionDates)
                val exDate = ExDate<ZonedDateTime>(params, dateList)
                event.add<VEvent>(exDate)
            }

            // RDATE (exceptions)
            Log.d("ADDITIONS", "COMMITMENT additions ${commitment.recurrenceAdditions}")
            val additionDates =
                commitment.recurrenceAdditions?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
                    ?.mapNotNull { dateStr ->
                        try {
                            ZonedDateTime.parse(dateStr)
                        } catch (e: Exception) {
                            Log.e("OCURRENCE", "Erro ao parsear adição: $dateStr", e)
                            null
                        }
                    }

            if (!additionDates.isNullOrEmpty()) {
                val params = ParameterList()
                params.add(Value.DATE_TIME)
                val dateList = DateList<ZonedDateTime>(additionDates)
                val rDate = RDate<ZonedDateTime>(params, dateList)
                event.add<VEvent>(rDate)
                Log.d("ADDITIONS", "Propriedade criada: $rDate")
            }
            Log.d("ADDITIONS", "${event.getProperty<RDate<ZonedDateTime>>(RDate.RDATE)}")

            // Período de busca
            val period: Period<Temporal> = Period(rangeStart, rangeEnd)

            // Recorrências
            val occurrences: Set<Period<ZonedDateTime>> = event.calculateRecurrenceSet(period)
            Log.d("OCURRENCE", "$occurrences")
            val controlRules = decoderControl(commitment.control)
            return@flatMap occurrences.map { p ->

                val controlRule = controlRules[p.start.toLocalDate().toString()]

                Occurrence(
                    id = commitment.id,
                    title = controlRule?.prefix?.let { "${it.uppercase()} - ${commitment.title}" } ?: commitment.title,
                    color = controlRule?.color ?: commitment.color,
                    date = p.start.toInstant(),
                    description = controlRule?.description ?: commitment.description,
                    prefix = controlRule?.prefix,
                    marker = controlRule?.marker,
                    isAlarmEnabled =
                        if (controlRule?.isAlarmEnabled != null) {
                            controlRule.isAlarmEnabled
                        } else commitment.isAlarmEnabled,
                    reminder = controlRule?.reminder ?: commitment.reminder
                )
            }

        } catch (e: Exception) {
            Log.e("OCURRENCE", "Erro processando '${commitment.title}': ${e.message}")
            emptyList()
        }
    }
}

fun getOcurrencesForDay(
    day: LocalDate, allMonthOccurrences: List<Occurrence>
): List<Occurrence> {

    val zoneId = ZoneId.systemDefault()
    val startOfDay = day.atStartOfDay(zoneId).toInstant()
    val endOfDay = day.plusDays(1).atStartOfDay(zoneId).toInstant()

    val ocurrencesForDay = allMonthOccurrences.filter {
        it.date == day
    }
    Log.d("OCURRENCE", "day: $day - ocurrences: $ocurrencesForDay")

    return allMonthOccurrences.filter {
        it.date!! >= startOfDay && it.date < endOfDay
    }
}


fun getNextOccurrences(
    commitments: List<Commitment>, count: Int
): List<Occurrence> {

    val zoneId = ZoneId.systemDefault()

    // Define o "Agora"
    val now = ZonedDateTime.now(zoneId)

    // Define um limite futuro razoável (ex: 2 anos) para garantir que a lib não calcule infinitamente
    // mas seja suficiente para encontrar as próximas 'count' ocorrências.
    val maxSearchEnd = now.plusYears(2)

    // Período de busca: De agora até daqui a 2 anos
    val period = Period(now, maxSearchEnd)

    // 1. Gera TODAS as ocorrências futuras de TODOS os compromissos
    val allFutureOccurrences = commitments.flatMap { commitment ->
        try {
            val dtstart = DtStart(ZonedDateTime.parse(commitment.dtstart))

            // --- CASO 1: Evento sem recorrência ---
            if (commitment.rruleString == null) {
                // Só adiciona se a data for DEPOIS de agora
                if (dtstart.date.isAfter(now)) {
                    return@flatMap listOf(
                        Occurrence(
                            id = commitment.id,
                            date = dtstart.date.toInstant(),
                            title = commitment.title,
                            color = commitment.color,
                            description = commitment.description,
                            prefix = null,
                            marker = null,
                            isAlarmEnabled = commitment.isAlarmEnabled,
                            reminder = commitment.reminder
                        )
                    )
                }
                return@flatMap emptyList()
            }

            // --- CASO 2: Evento com recorrência ---
            val event = VEvent(dtstart.date, commitment.title)

            // RRULE (Lógica idêntica à getUpcomingOcurrences)
            if (commitment.rruleString.contains("RRULE")) {
                val rruleString = commitment.rruleString.split(";")[0].substring(6)
                event.add<VEvent>(RRule<ZonedDateTime>(Recur(rruleString)))
            } else {
                event.add<VEvent>(RRule<ZonedDateTime>(Recur<ZonedDateTime>(commitment.rruleString)))
            }

            // EXDATE (Exceções)
            val exceptionDates =
                commitment.recurrenceExceptions?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.mapNotNull {
                    try {
                        ZonedDateTime.parse(it)
                    } catch (e: Exception) {
                        null
                    }
                }

            if (!exceptionDates.isNullOrEmpty()) {
                val params = ParameterList(listOf(Value.DATE_TIME))
                val dateList = DateList<ZonedDateTime>(exceptionDates)
                val exDate = ExDate<ZonedDateTime>(params, dateList)
                event.add<VEvent>(exDate)
            }

            // RDATE (Adições)
            val additionDates =
                commitment.recurrenceAdditions?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.mapNotNull {
                    try {
                        ZonedDateTime.parse(it)
                    } catch (e: Exception) {
                        null
                    }
                }

            if (!additionDates.isNullOrEmpty()) {
                val params = ParameterList(listOf(Value.DATE_TIME))
                val dateList = DateList<ZonedDateTime>(additionDates)
                val rDate = RDate<ZonedDateTime>(params, dateList)
                event.add<VEvent>(rDate)
            }

            // Calcula as recorrências futuras
            val occurrencesSet: Set<Period<ZonedDateTime>> = event.calculateRecurrenceSet(period)

            // Aplica as regras de controle (decoderControl)
            val controlRules = decoderControl(commitment.control)

            return@flatMap occurrencesSet.map { p ->
                val controlRule = controlRules[p.start.toLocalDate().toString()]

                Occurrence(
                    id = commitment.id,
                    title = controlRule?.prefix?.let { "${it.uppercase()} - ${commitment.title}" } ?: commitment.title,
                    color = controlRule?.color ?: commitment.color,
                    date = p.start.toInstant(),
                    description = controlRule?.description ?: commitment.description,
                    prefix = controlRule?.prefix,
                    marker = controlRule?.marker)
            }

        } catch (e: Exception) {
            Log.e("NEXT_OCCURRENCES", "Erro processando '${commitment.title}': ${e.message}")
            emptyList()
        }
    }

    // 2. Ordena todas as ocorrências por data e pega as primeiras 'count'
    return allFutureOccurrences.sortedBy { it.date }.take(count)
}