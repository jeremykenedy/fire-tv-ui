.class public final Lcom/jeremykenedy/firetv/ui/StatusBarStyleAction;
.super Ljava/lang/Object;
.implements Ln4/a;
.implements Ljava/lang/Runnable;

.field private final context:Landroid/content/Context;

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lcom/jeremykenedy/firetv/ui/StatusBarStyleAction;->context:Landroid/content/Context;
    return-void
.end method

.method public a()Ljava/lang/Object;
    .locals 1
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/StatusBarStyleAction;->context:Landroid/content/Context;
    invoke-static {v0, p0}, Lcom/jeremykenedy/firetv/ui/StatusBarStyleDialog;->show(Landroid/content/Context;Ljava/lang/Runnable;)V
    sget-object v0, Lb4/n;->a:Lb4/n;
    return-object v0
.end method

.method public run()V
    .locals 9
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/HomePresentation;->current()Landroid/app/Activity;
    move-result-object v0
    instance-of v1, v0, Lcom/jeremykenedy/firetv/ui/MainActivity;
    if-eqz v1, :done
    check-cast v0, Lcom/jeremykenedy/firetv/ui/MainActivity;
    iget-object v0, v0, Lcom/jeremykenedy/firetv/ui/MainActivity;->A:LQ3/T3;
    if-eqz v0, :done
    iget-object v1, p0, Lcom/jeremykenedy/firetv/ui/StatusBarStyleAction;->context:Landroid/content/Context;
    invoke-static {v1}, Lcom/jeremykenedy/firetv/ui/DeviceSettings;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;
    move-result-object v1
    const-string v2, "tinted_status_bar"
    const/4 v3, 0x0
    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v2
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object v2
    iget-object v3, v0, LQ3/T3;->J:LN/g0;
    invoke-virtual {v3, v2}, LN/g0;->setValue(Ljava/lang/Object;)V
    const-string v2, "status_bar_bg_color"
    sget-wide v3, Lg0/v;->k:J
    const/4 v5, 0x0
    invoke-static {v1, v2, v3, v4, v5}, LQ3/P;->h(Landroid/content/SharedPreferences;Ljava/lang/String;JI)Lb4/g;
    move-result-object v2
    iget-object v3, v2, Lb4/g;->g:Ljava/lang/Object;
    iget-object v4, v0, LQ3/T3;->M:LN/g0;
    invoke-virtual {v4, v3}, LN/g0;->setValue(Ljava/lang/Object;)V
    iget-object v3, v2, Lb4/g;->h:Ljava/lang/Object;
    iget-object v4, v0, LQ3/T3;->N:LN/g0;
    invoke-virtual {v4, v3}, LN/g0;->setValue(Ljava/lang/Object;)V
    const-string v2, "status_bar_text_color"
    sget-wide v3, Lg0/v;->k:J
    const/16 v5, 0x64
    invoke-static {v1, v2, v3, v4, v5}, LQ3/P;->h(Landroid/content/SharedPreferences;Ljava/lang/String;JI)Lb4/g;
    move-result-object v2
    iget-object v3, v2, Lb4/g;->g:Ljava/lang/Object;
    iget-object v4, v0, LQ3/T3;->O:LN/g0;
    invoke-virtual {v4, v3}, LN/g0;->setValue(Ljava/lang/Object;)V
    iget-object v3, v2, Lb4/g;->h:Ljava/lang/Object;
    iget-object v4, v0, LQ3/T3;->P:LN/g0;
    invoke-virtual {v4, v3}, LN/g0;->setValue(Ljava/lang/Object;)V
    :done
    return-void
.end method
