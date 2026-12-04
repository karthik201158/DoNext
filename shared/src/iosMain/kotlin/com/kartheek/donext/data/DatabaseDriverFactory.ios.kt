package com.kartheek.donext.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.kartheek.donext.shared.db.DoNextDatabase

class IOSDatabaseDriverFactory : DatabaseDriverFactory {
    override fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = DoNextDatabase.Schema,
            name = "donext.db"
        )
    }
}
