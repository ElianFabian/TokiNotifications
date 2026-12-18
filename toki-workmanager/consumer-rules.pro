# WorkManager 2.10 opens its generated Room database through a no-argument constructor.
-keep,allowoptimization class androidx.work.impl.WorkDatabase_Impl {
    public <init>();
}
