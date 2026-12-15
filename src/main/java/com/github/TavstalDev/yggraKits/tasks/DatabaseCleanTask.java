package com.github.TavstalDev.yggraKits.tasks;

import com.github.TavstalDev.yggraKits.KitsPlugin;
import com.github.TavstalDev.yggraKits.database.IKitsDatabase;
import com.github.TavstalDev.yggraLib.api.database.QueryCondition;
import com.github.TavstalDev.yggraLib.api.scheduler.YggraTask;

/**
 * Periodic task that removes expired kit cooldown records from the database.
 */
public class DatabaseCleanTask extends YggraTask {

    /**
     * {@inheritDoc}
     */
    @Override
    public void run() {
        try {
            IKitsDatabase database = KitsPlugin.instance.getService(IKitsDatabase.class);
            if (database == null)
            {
                this.cancel();
                return;
            }
            database.cooldowns().deleteByCriteria(QueryCondition.lt("expiresAt", System.currentTimeMillis()));
        }
        catch (Exception ex) {
            KitsPlugin.instance.logger().error("Failed to auto clean database.", ex);
            this.cancel();
        }
    }
}
