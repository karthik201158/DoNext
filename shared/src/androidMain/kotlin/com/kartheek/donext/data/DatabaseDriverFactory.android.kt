package com.kartheek.donext.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.kartheek.donext.shared.db.DoNextDatabase

class AndroidDatabaseDriverFactory(private val context: Context) : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = DoNextDatabase.Schema,
            context = context,
            name = "donext.db"
        )
    }
}
