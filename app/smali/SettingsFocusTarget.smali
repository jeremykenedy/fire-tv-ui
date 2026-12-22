.class public final Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;
.super Ljava/lang/Object;
.implements Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn$Target;

.field private model:Ljava/lang/ref/WeakReference;
.field private requesters:Ljava/lang/ref/WeakReference;

.method public constructor <init>(LQ3/T3;Ljava/util/List;)V
    .locals 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    new-instance v0, Ljava/lang/ref/WeakReference;
    invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    iput-object v0, p0, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;->model:Ljava/lang/ref/WeakReference;
    new-instance v0, Ljava/lang/ref/WeakReference;
    invoke-direct {v0, p2}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    iput-object v0, p0, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;->requesters:Ljava/lang/ref/WeakReference;
    return-void
.end method

.method public static register(LQ3/T3;Ljava/util/List;)V
    .locals 1
    new-instance v0, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;
    invoke-direct {v0, p0, p1}, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;-><init>(LQ3/T3;Ljava/util/List;)V
    invoke-static {p0, v0}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->register(Ljava/lang/Object;Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn$Target;)V
    return-void
.end method

.method public static restore()Z
    .locals 5
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SettingsFocusReturn;->closing()Ljava/lang/Runnable;
    move-result-object v0
    if-eqz v0, :absent
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
    move-result-object v1
    new-instance v2, Landroid/os/Handler;
    invoke-direct {v2, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
    # Wait for the popup's Compose focus target to leave the scene.
    const-wide/16 v3, 0x50
    invoke-virtual {v2, v0, v3, v4}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    const/4 v0, 0x1
    return v0
    :absent
    const/4 v0, 0x0
    return v0
.end method

.method public identities()[Ljava/lang/String;
    .locals 5
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;->model:Ljava/lang/ref/WeakReference;
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, LQ3/T3;
    const/4 v1, 0x0
    if-eqz v0, :empty
    invoke-virtual {v0}, LQ3/T3;->k()Ljava/util/List;
    move-result-object v0
    invoke-interface {v0}, Ljava/util/List;->size()I
    move-result v2
    new-array v3, v2, [Ljava/lang/String;
    :loop
    if-ge v1, v2, :done
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, LQ3/q;
    iget-object v4, v4, LQ3/q;->b:Ljava/lang/String;
    aput-object v4, v3, v1
    add-int/lit8 v1, v1, 0x1
    goto :loop
    :empty
    new-array v3, v1, [Ljava/lang/String;
    :done
    return-object v3
.end method

.method public selectedIndex()I
    .locals 1
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;->model:Ljava/lang/ref/WeakReference;
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, LQ3/T3;
    if-eqz v0, :absent
    invoke-virtual {v0}, LQ3/T3;->r()I
    move-result v0
    return v0
    :absent
    const/4 v0, 0x0
    return v0
.end method

.method public settingsOpen()Z
    .locals 1
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;->model:Ljava/lang/ref/WeakReference;
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, LQ3/T3;
    if-eqz v0, :absent
    iget-object v0, v0, LQ3/T3;->m0:LN/g0;
    invoke-virtual {v0}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/Boolean;
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v0
    return v0
    :absent
    const/4 v0, 0x1
    return v0
.end method

.method public focus(I)V
    .locals 2
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/SettingsFocusTarget;->requesters:Ljava/lang/ref/WeakReference;
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/util/List;
    if-eqz v0, :done
    invoke-static {p1, v0}, Lc4/r;->D0(ILjava/util/List;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Le0/p;
    if-eqz v0, :done
    :try_start
    invoke-virtual {v0}, Le0/p;->b()V
    :try_end
    .catch Ljava/lang/IllegalStateException; {:try_start .. :try_end} :unavailable
    :done
    return-void
    :unavailable
    move-exception v1
    return-void
.end method
