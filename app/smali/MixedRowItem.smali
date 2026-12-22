.class public final Lcom/jeremykenedy/firetv/ui/MixedRowItem;
.super Ljava/lang/Object;
.implements Ln4/g;
.field private cards:LQ3/r3;
.field private widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;
.field private slots:Ljava/util/List;
.field private requesters:Ljava/util/List;
.method public constructor <init>(LQ3/r3;Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;Ljava/util/List;Ljava/util/List;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->cards:LQ3/r3;
    iput-object p2, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;
    iput-object p3, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->slots:Ljava/util/List;
    iput-object p4, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->requesters:Ljava/util/List;
    return-void
.end method
.method public f(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6
    check-cast p2, Ljava/lang/Integer;
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I
    move-result v0
    iget-object v1, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->slots:Ljava/util/List;
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;
    iget v2, v1, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;->column:I
    if-ltz v2, :card
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->widgets:Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;
    iget-object v3, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->requesters:Ljava/util/List;
    check-cast p2, Ljava/lang/Integer;
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I
    move-result v4
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Le0/p;
    check-cast p3, LN/p;
    invoke-virtual {v0, v2, v3, p3}, Lcom/jeremykenedy/firetv/ui/MixedWidgetRenderer;->draw(ILe0/p;LN/p;)V
    goto :done
    :card
    iget-object v2, p0, Lcom/jeremykenedy/firetv/ui/MixedRowItem;->cards:LQ3/r3;
    iput v0, v2, LQ3/r3;->mixedIndex:I
    iget v0, v1, Lcom/jeremykenedy/firetv/ui/HomeContentSlot;->card:I
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v0
    const/4 v1, 0x0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v1
    invoke-interface {v2, p1, v0, p3, v1}, Ln4/g;->f(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    const/4 v0, -0x1
    iput v0, v2, LQ3/r3;->mixedIndex:I
    :done
    sget-object v0, Lb4/n;->a:Lb4/n;
    return-object v0
.end method
