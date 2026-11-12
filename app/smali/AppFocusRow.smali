.class public final Lcom/jeremykenedy/firetv/ui/AppFocusRow;
.super Ljava/lang/Object;

.method public static draw(Ljava/util/Map;LN/p;Ln4/a;Ln4/a;Ln4/a;)V
    .locals 13
    const-string v0, "Icons_Shadow"
    invoke-interface {p0, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v4
    if-nez v4, :ready
    invoke-static {v0, p0}, LA/p;->c(Ljava/lang/String;Ljava/util/Map;)Le0/p;
    move-result-object v4
    :ready
    check-cast v4, Le0/p;
    sget-object v0, Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;->b:LN/S0;
    invoke-virtual {p1, v0}, LN/p;->k(LN/m0;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/content/Context;
    new-instance v5, Lcom/jeremykenedy/firetv/ui/AppFocusAction;
    invoke-direct {v5, v0}, Lcom/jeremykenedy/firetv/ui/AppFocusAction;-><init>(Landroid/content/Context;)V
    const-string v0, "App hover growth and shadow"
    const/4 v1, 0x0
    const/4 v2, 0x0
    const/4 v3, 0x0
    move-object v6, p2
    move-object/from16 v7, p3
    move-object/from16 v8, p4
    const/4 v9, 0x0
    move-object v10, p1
    const/4 v11, 0x0
    const/16 v12, 0x41c
    invoke-static/range {v0 .. v12}, LA3/a;->A(Ljava/lang/String;ZZZLe0/p;Ln4/a;Ln4/a;Ln4/a;Ln4/a;Ln4/c;LN/p;II)V
    return-void
.end method
