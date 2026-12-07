package de.thm.mse.wise2627.skinsentry.ui.navigation

import androidx.lifecycle.ViewModel

/**
 * Gerüst für die Eingaben des Prüfablaufs (Region, Alter, Hauttyp, Foto). Wird über
 * [checkFlowViewModel] am Back-Stack-Eintrag von [CheckGraph] gehalten, lebt also über alle
 * Schritte hinweg und endet mit dem Graphen. Felder kommen mit #18/#19/#23.
 */
class CheckFlowViewModel : ViewModel()
